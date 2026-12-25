import 'package:flutter_svg/flutter_svg.dart';
import 'package:image_picker/image_picker.dart';
import 'package:material_ui/material_ui.dart';
import '../../core/data/lapor_repository.dart';
import '../../core/state/app_controller.dart';
import '../../core/theme/app_theme.dart';
import '../../core/widgets/lapor_shell.dart';
import 'inbox_screen.dart';

class ReportScreen extends StatefulWidget {
  final AppController controller;

  const ReportScreen({super.key, required this.controller});

  @override
  State<ReportScreen> createState() => _ReportScreenState();
}

class _ReportScreenState extends State<ReportScreen> {
  int _tabIndex = 0; // 0 = Laporan, 1 = Tanggapan
  ServiceItem? _selectedService;
  String _searchQuery = '';
  String? _attachmentLabel;
  String? _imagePath;
  bool _submitting = false;
  bool _loadingServices = true;
  bool _loadingQuestions = false;
  String? _loadError;
  List<ServiceItem> _services = [];
  List<ServiceQuestion> _questions = [];
  final Map<int, TextEditingController> _textCtrls = {};
  final Map<int, String?> _choices = {};
  List<ReportItem> _history = [];

  @override
  void initState() {
    super.initState();
    _loadServices();
    _loadHistory();
  }

  Future<void> _loadServices() async {
    setState(() {
      _loadingServices = true;
      _loadError = null;
    });
    try {
      final data = await widget.controller.repo.fetchServices();
      if (mounted) setState(() => _services = data);
    } catch (_) {
      if (mounted) {
        setState(() => _loadError = 'Daftar layanan gagal dimuat. Periksa koneksi lalu coba lagi.');
      }
    } finally {
      if (mounted) setState(() => _loadingServices = false);
    }
  }

  Future<void> _selectService(ServiceItem? service) async {
    for (final c in _textCtrls.values) {
      c.dispose();
    }
    _textCtrls.clear();
    _choices.clear();
    setState(() {
      _selectedService = service;
      _questions = [];
      _loadError = null;
      _loadingQuestions = service != null;
    });
    if (service == null) return;
    try {
      final q = await widget.controller.repo.fetchServiceQuestions(service.id);
      if (!mounted) return;
      setState(() {
        _questions = q;
        for (final item in q) {
          if (!item.hasOptions) _textCtrls[item.id] = TextEditingController();
        }
      });
    } catch (_) {
      if (mounted) setState(() => _loadError = 'Pertanyaan layanan gagal dimuat. Coba pilih ulang.');
    } finally {
      if (mounted) setState(() => _loadingQuestions = false);
    }
  }

  Future<void> _loadHistory() async {
    final data = await widget.controller.repo.fetchReports();
    if (mounted) setState(() => _history = data);
  }

  Future<void> _pickEvidence(String type) async {
    final picker = ImagePicker();
    if (type == 'Kamera') {
      final f = await picker.pickImage(source: ImageSource.camera);
      if (f != null && mounted) {
        setState(() {
          _imagePath = f.path;
          _attachmentLabel = 'Kamera: ${f.name}';
        });
      }
      return;
    }
    if (type == 'Gambar') {
      final f = await picker.pickImage(source: ImageSource.gallery);
      if (f != null && mounted) {
        setState(() {
          _imagePath = f.path;
          _attachmentLabel = 'Gambar: ${f.name}';
        });
      }
      return;
    }
    if (type == 'Video') {
      final f = await picker.pickVideo(source: ImageSource.gallery);
      if (f != null && mounted) {
        setState(() {
          _imagePath = f.path;
          _attachmentLabel = 'Video: ${f.name}';
        });
      }
      return;
    }
    if (mounted) {
      setState(() => _attachmentLabel = 'Audio: rekaman_bukti.m4a (Staging)');
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Lampiran Audio siap ditambahkan (mode staging).')),
      );
    }
  }

  Future<void> _submit() async {
    final service = _selectedService;
    if (service == null) {
      await _showSelectOptionDialog();
      return;
    }
    final responses = <int, List<String>>{};
    for (final q in _questions) {
      final value = q.hasOptions ? (_choices[q.id] ?? '') : (_textCtrls[q.id]?.text.trim() ?? '');
      if (q.isMandatory && value.isEmpty) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('Mohon isi: ${q.question.isEmpty ? q.title : q.question}')),
        );
        return;
      }
      responses[q.id] = [value];
    }
    setState(() => _submitting = true);
    final item = await widget.controller.repo.submitReport(
      service: service,
      questions: _questions,
      responses: responses,
      imagePath: _imagePath,
    );
    await _loadHistory();
    if (!mounted) return;
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(
          item.syncStatus == SyncStatus.synced
              ? 'Laporan terkirim ke server.'
              : 'Laporan belum terkirim (tersimpan di perangkat). Pastikan sudah masuk dan terhubung internet.',
        ),
      ),
    );
    for (final c in _textCtrls.values) {
      c.clear();
    }
    setState(() {
      _choices.clear();
      _submitting = false;
      _attachmentLabel = null;
      _imagePath = null;
      _tabIndex = 1;
    });
  }

  Future<void> _showSelectOptionDialog() async {
    await showDialog<void>(
      context: context,
      builder: (ctx) => AlertDialog(
        backgroundColor: AppColors.white,
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(10)),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Container(
              width: 60,
              height: 60,
              decoration: BoxDecoration(
                shape: BoxShape.circle,
                border: Border.all(color: Colors.orange.shade200, width: 2.5),
              ),
              child: const Icon(Icons.priority_high, color: Colors.orange, size: 34),
            ),
            const SizedBox(height: 16),
            const Text(
              'Please select an option for reporting an issue',
              textAlign: TextAlign.center,
              style: TextStyle(
                color: AppColors.textDark,
                fontWeight: FontWeight.bold,
                fontSize: 16,
              ),
            ),
          ],
        ),
        actions: [
          ElevatedButton(
            onPressed: () => Navigator.pop(ctx),
            child: const Text('Baik'),
          ),
        ],
      ),
    );
  }

  @override
  void dispose() {
    for (final c in _textCtrls.values) {
      c.dispose();
    }
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return LaporInnerScaffold(
      controller: widget.controller,
      title: widget.controller.tr('Get Involved', 'LAPOR'),
      body: Column(
        children: [
          const SizedBox(height: 6),
          LaporSegmentedTabs(
            tabs: const ['Laporan', 'Tanggapan'],
            selectedIndex: _tabIndex,
            onSelected: (i) => setState(() => _tabIndex = i),
          ),
          const SizedBox(height: 12),
          Expanded(
            child: _tabIndex == 0 ? _buildLaporanTab() : _buildTanggapanTab(),
          ),
        ],
      ),
    );
  }

  Widget _buildLaporanTab() {
    final filteredOptions = _searchQuery.trim().isEmpty
        ? _services
        : _services
            .where((o) => o.name.toLowerCase().contains(_searchQuery.toLowerCase()))
            .toList();

    return Column(
      children: [
        Expanded(
          child: ListView(
            padding: const EdgeInsets.symmetric(horizontal: 16),
            children: [
              TextField(
                decoration: const InputDecoration(
                  hintText: 'Search barriers',
                ),
                onChanged: (v) => setState(() => _searchQuery = v),
              ),
              const SizedBox(height: 12),
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      const Row(
                        children: [
                          Icon(Icons.add_box, color: AppColors.coralRed, size: 22),
                          SizedBox(width: 12),
                          Expanded(
                            child: Text(
                              'Apa yang ingin Anda laporkan?*',
                              style: TextStyle(
                                fontSize: 15,
                                fontWeight: FontWeight.w500,
                              ),
                            ),
                          ),
                        ],
                      ),
                      const SizedBox(height: 14),
                      if (_loadingServices)
                        const Padding(
                          padding: EdgeInsets.symmetric(vertical: 12),
                          child: Center(child: CircularProgressIndicator()),
                        )
                      else
                        DropdownButtonFormField<ServiceItem>(
                          isExpanded: true,
                          initialValue: filteredOptions.contains(_selectedService)
                              ? _selectedService
                              : null,
                          hint: const Text('Silakan pilih salah satu opsi'),
                          decoration: const InputDecoration(
                            border: UnderlineInputBorder(),
                            enabledBorder: UnderlineInputBorder(
                              borderSide: BorderSide(color: AppColors.borderLight),
                            ),
                            filled: false,
                            contentPadding: EdgeInsets.symmetric(vertical: 8),
                          ),
                          items: filteredOptions
                              .map((o) => DropdownMenuItem(value: o, child: Text(o.name)))
                              .toList(),
                          onChanged: _selectService,
                        ),
                      if (_loadError != null) ...[
                        const SizedBox(height: 10),
                        Text(_loadError!, style: const TextStyle(color: AppColors.coralRed)),
                        TextButton(
                          onPressed: _selectedService == null
                              ? _loadServices
                              : () => _selectService(_selectedService),
                          child: const Text('Coba lagi'),
                        ),
                      ],
                      if (_loadingQuestions)
                        const Padding(
                          padding: EdgeInsets.symmetric(vertical: 12),
                          child: Center(child: CircularProgressIndicator()),
                        ),
                      for (final q in _questions) ...[
                        const SizedBox(height: 14),
                        if (q.hasOptions)
                          DropdownButtonFormField<String>(
                            isExpanded: true,
                            initialValue: _choices[q.id],
                            decoration: InputDecoration(
                              labelText: '${q.question.isEmpty ? q.title : q.question}${q.isMandatory ? ' *' : ''}',
                              border: const UnderlineInputBorder(),
                              filled: false,
                            ),
                            items: q.options.entries
                                .map((e) => DropdownMenuItem(value: e.key, child: Text(e.value)))
                                .toList(),
                            onChanged: (v) => setState(() => _choices[q.id] = v),
                          )
                        else
                          TextField(
                            controller: _textCtrls[q.id],
                            maxLines: 3,
                            minLines: 1,
                            decoration: InputDecoration(
                              labelText: '${q.question.isEmpty ? q.title : q.question}${q.isMandatory ? ' *' : ''}',
                              border: const UnderlineInputBorder(),
                              filled: false,
                            ),
                          ),
                      ],
                      if (_attachmentLabel != null) ...[
                        const SizedBox(height: 10),
                        Chip(
                          label: Text(_attachmentLabel!),
                          onDeleted: () => setState(() {
                            _attachmentLabel = null;
                            _imagePath = null;
                          }),
                        ),
                      ],
                    ],
                  ),
                ),
              ),
            ],
          ),
        ),
        // Bottom 4 Evidence Buttons + Red Kirim Button matching 10_lapor.png
        Padding(
          padding: const EdgeInsets.fromLTRB(16, 8, 16, 16),
          child: Column(
            children: [
              Row(
                children: [
                  _evidenceBtn('Kamera', 'assets/icons/camera_add.svg'),
                  const SizedBox(width: 8),
                  _evidenceBtn('Gambar', 'assets/icons/image_add.svg'),
                  const SizedBox(width: 8),
                  _evidenceBtn('Video', 'assets/icons/video_add.svg'),
                  const SizedBox(width: 8),
                  _evidenceBtn('Audio', 'assets/icons/voice_add.svg'),
                ],
              ),
              const SizedBox(height: 14),
              SizedBox(
                width: 210,
                child: ElevatedButton(
                  onPressed: _submitting ? null : _submit,
                  child: Text(
                    _submitting ? 'Mengirim...' : 'Kirim',
                    style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w600),
                  ),
                ),
              ),
            ],
          ),
        ),
      ],
    );
  }

  Widget _evidenceBtn(String label, String svgAsset) {
    return Expanded(
      child: InkWell(
        onTap: () => _pickEvidence(label),
        borderRadius: BorderRadius.circular(8),
        child: Container(
          padding: const EdgeInsets.symmetric(vertical: 10),
          decoration: BoxDecoration(
            color: AppColors.chipGrey,
            borderRadius: BorderRadius.circular(8),
          ),
          child: Column(
            children: [
              SvgPicture.asset(
                svgAsset,
                width: 20,
                height: 20,
                colorFilter: const ColorFilter.mode(
                  AppColors.textDark,
                  BlendMode.srcIn,
                ),
              ),
              const SizedBox(height: 4),
              Text(
                label,
                style: const TextStyle(
                  color: AppColors.textDark,
                  fontSize: 11,
                  fontWeight: FontWeight.w500,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildTanggapanTab() {
    return Column(
      children: [
        Align(
          alignment: Alignment.centerRight,
          child: TextButton.icon(
            onPressed: () => Navigator.of(context).push(
              MaterialPageRoute(
                builder: (_) => InboxScreen(repo: widget.controller.repo),
              ),
            ),
            icon: const Icon(Icons.inbox_outlined, size: 18),
            label: const Text('Lihat per status'),
          ),
        ),
        Expanded(
          child: _history.isEmpty
              ? const Padding(
                  padding: EdgeInsets.all(20),
                  child: Align(
                    alignment: Alignment.topLeft,
                    child: Text(
                      'There are no challenges recorded under the “Report” section',
                      style: TextStyle(color: AppColors.textDark, fontSize: 15),
                    ),
                  ),
                )
              : ListView.separated(
                  padding: const EdgeInsets.all(16),
                  itemCount: _history.length,
                  separatorBuilder: (_, _) => const SizedBox(height: 10),
                  itemBuilder: (_, idx) {
                    final item = _history[idx];
                    return Card(
                      child: ListTile(
                        title: Text(item.category, style: const TextStyle(fontWeight: FontWeight.w600)),
                        subtitle: Text('${item.facilityName}\n${item.description}\n${item.createdAt}'),
                        isThreeLine: true,
                        trailing: Chip(
                          label: Text(item.status),
                          backgroundColor: AppColors.coralRed.withValues(alpha: 0.14),
                        ),
                      ),
                    );
                  },
                ),
        ),
      ],
    );
  }
}
