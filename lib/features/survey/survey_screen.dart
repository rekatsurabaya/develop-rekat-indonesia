import 'dart:convert';
import 'package:flutter_svg/flutter_svg.dart';
import 'package:material_ui/material_ui.dart';
import 'package:shared_preferences/shared_preferences.dart';
import '../../core/state/app_controller.dart';
import '../../core/theme/app_theme.dart';
import '../../core/widgets/lapor_shell.dart';

class SurveyScreen extends StatefulWidget {
  final AppController controller;

  const SurveyScreen({super.key, required this.controller});

  @override
  State<SurveyScreen> createState() => _SurveyScreenState();
}

class _SurveyScreenState extends State<SurveyScreen> {
  int _tabIndex = 0; // 0 = Survei, 1 = Ringkasan
  List<Map<String, String>> _responses = [];
  List<Map<String, String>> _surveys = const [
    {
      'id': 'stok_obat',
      'title': 'Stok Obat Kurang',
      'question': 'Apakah faskes Anda mengalami kekosongan stok OAT bulan ini?',
    },
    {
      'id': 'umpan_balik',
      'title': 'Umpan Balik Kualitas Aplikasi',
      'question': 'Bagaimana pengalaman Anda menggunakan aplikasi Lapor TBC?',
    },
  ];
  static const String _storageKey = 'lapor_tbc_survey_responses';

  @override
  void initState() {
    super.initState();
    _loadSurveys();
    _loadResponses();
  }

  Future<void> _loadSurveys() async {
    final remote = await widget.controller.repo.fetchSurveys(
      languageId: widget.controller.languageId,
    );
    if (mounted && remote.isNotEmpty) {
      setState(() => _surveys = remote);
    }
  }

  Future<void> _loadResponses() async {
    final prefs = await SharedPreferences.getInstance();
    final raw = prefs.getStringList(_storageKey) ?? [];
    if (mounted) {
      setState(() {
        _responses = raw
            .map((s) => Map<String, String>.from(jsonDecode(s) as Map))
            .toList()
            .reversed
            .toList();
      });
    }
  }

  Future<void> _openSurveyForm(Map<String, String> survey) async {
    final noteCtrl = TextEditingController();
    String answer = 'Ya / Baik';

    final ok = await showDialog<bool>(
      context: context,
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, setDlg) => AlertDialog(
          title: Text(survey['title']!),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(survey['question']!),
              const SizedBox(height: 12),
              DropdownButtonFormField<String>(
                initialValue: answer,
                items: const [
                  DropdownMenuItem(value: 'Ya / Baik', child: Text('Ya / Baik')),
                  DropdownMenuItem(value: 'Tidak / Cukup', child: Text('Tidak / Cukup')),
                  DropdownMenuItem(value: 'Perlu Perhatian', child: Text('Perlu Perhatian')),
                ],
                onChanged: (v) {
                  if (v != null) setDlg(() => answer = v);
                },
              ),
              const SizedBox(height: 10),
              TextField(
                controller: noteCtrl,
                decoration: const InputDecoration(labelText: 'Catatan tambahan'),
              ),
            ],
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(ctx, false),
              child: const Text('Batal'),
            ),
            ElevatedButton(
              onPressed: () => Navigator.pop(ctx, true),
              child: const Text('Kirim'),
            ),
          ],
        ),
      ),
    );

    if (ok == true) {
      final note = noteCtrl.text.trim();
      await widget.controller.repo.submitSurveyResponse(
        surveyId: survey['id']!,
        title: survey['title']!,
        answer: answer,
        note: note,
      );
      final prefs = await SharedPreferences.getInstance();
      final existing = prefs.getStringList(_storageKey) ?? [];
      existing.add(
        jsonEncode({
          'title': survey['title']!,
          'answer': answer,
          'note': note,
          'time': DateTime.now().toIso8601String().substring(0, 16).replaceFirst('T', ' '),
        }),
      );
      await prefs.setStringList(_storageKey, existing);
      await widget.controller.repo.addNotification(
        title: 'Survei terkirim',
        body: 'Jawaban Anda untuk "${survey['title']}" telah tersimpan.',
      );
      await _loadResponses();
      if (mounted) setState(() => _tabIndex = 1);
    }
  }

  @override
  Widget build(BuildContext context) {
    return LaporInnerScaffold(
      controller: widget.controller,
      title: 'Survei',
      body: Column(
        children: [
          const SizedBox(height: 6),
          LaporSegmentedTabs(
            tabs: const ['Survei', 'Ringkasan'],
            selectedIndex: _tabIndex,
            onSelected: (i) => setState(() => _tabIndex = i),
          ),
          const SizedBox(height: 14),
          Expanded(
            child: _tabIndex == 0 ? _buildSurveiList() : _buildRingkasanList(),
          ),
        ],
      ),
    );
  }

  Widget _buildSurveiList() {
    return ListView.separated(
      padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 8),
      itemCount: _surveys.length,
      separatorBuilder: (_, _) => const SizedBox(height: 14),
      itemBuilder: (context, idx) {
        final s = _surveys[idx];
        return InkWell(
          onTap: () => _openSurveyForm(s),
          borderRadius: BorderRadius.circular(10),
          child: Padding(
            padding: const EdgeInsets.symmetric(vertical: 6),
            child: Row(
              children: [
                SvgPicture.asset(
                  'assets/icons/survey.svg',
                  width: 30,
                  height: 30,
                  colorFilter: const ColorFilter.mode(
                    AppColors.toscaGreen,
                    BlendMode.srcIn,
                  ),
                ),
                const SizedBox(width: 16),
                Expanded(
                  child: Text(
                    s['title']!,
                    textAlign: TextAlign.center,
                    style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w500),
                  ),
                ),
                const SizedBox(width: 30),
              ],
            ),
          ),
        );
      },
    );
  }

  Widget _buildRingkasanList() {
    if (_responses.isEmpty) {
      return const Center(
        child: Text(
          'Belum ada ringkasan survei yang diisi.',
          style: TextStyle(color: AppColors.textMuted),
        ),
      );
    }
    return ListView.separated(
      padding: const EdgeInsets.all(16),
      itemCount: _responses.length,
      separatorBuilder: (_, _) => const SizedBox(height: 10),
      itemBuilder: (_, idx) {
        final r = _responses[idx];
        return Card(
          child: ListTile(
            title: Text(r['title'] ?? '', style: const TextStyle(fontWeight: FontWeight.w600)),
            subtitle: Text('${r['answer']} • ${r['note']}\n${r['time']}'),
            isThreeLine: true,
          ),
        );
      },
    );
  }
}
