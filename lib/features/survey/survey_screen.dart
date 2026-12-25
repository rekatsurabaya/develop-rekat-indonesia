import 'dart:convert';
import 'package:flutter_svg/flutter_svg.dart';
import 'package:material_ui/material_ui.dart';
import 'package:shared_preferences/shared_preferences.dart';
import '../../core/data/lapor_repository.dart';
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
  List<SurveyItem> _surveys = [];
  bool _loading = true;
  String? _error;
  static const String _storageKey = 'lapor_tbc_survey_responses';

  @override
  void initState() {
    super.initState();
    _loadSurveys();
    _loadResponses();
  }

  Future<void> _loadSurveys() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final remote = await widget.controller.repo.fetchSurveys(
        languageId: widget.controller.languageId,
      );
      if (mounted) setState(() => _surveys = remote);
    } catch (_) {
      if (mounted) {
        setState(() => _error = 'Daftar survei gagal dimuat. Periksa koneksi lalu coba lagi.');
      }
    } finally {
      if (mounted) setState(() => _loading = false);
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

  Future<void> _openSurveyForm(SurveyItem survey) async {
    List<SurveySectionData> sections;
    try {
      sections = await widget.controller.repo.fetchSurveySections(
        survey.id,
        languageId: widget.controller.languageId,
      );
    } catch (_) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Pertanyaan survei gagal dimuat. Coba lagi.')),
        );
      }
      return;
    }
    final questions = [for (final s in sections) ...s.questions];
    if (!mounted) return;
    if (questions.isEmpty) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Survei ini belum memiliki pertanyaan.')),
      );
      return;
    }

    final textCtrls = {
      for (final q in questions)
        if (!q.hasOptions) q.id: TextEditingController(),
    };
    final choices = <int, String?>{};
    String? missing;

    final ok = await showDialog<bool>(
      context: context,
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, setDlg) => AlertDialog(
          title: Text(survey.name),
          content: SizedBox(
            width: double.maxFinite,
            child: SingleChildScrollView(
              child: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  for (final q in questions) ...[
                    const SizedBox(height: 10),
                    Text('${q.question.isEmpty ? q.title : q.question}${q.isMandatory ? ' *' : ''}'),
                    const SizedBox(height: 6),
                    if (q.hasOptions)
                      DropdownButtonFormField<String>(
                        isExpanded: true,
                        initialValue: choices[q.id],
                        items: q.options.entries
                            .map((e) => DropdownMenuItem(value: e.key, child: Text(e.value)))
                            .toList(),
                        onChanged: (v) => setDlg(() => choices[q.id] = v),
                      )
                    else
                      TextField(controller: textCtrls[q.id], maxLines: 3, minLines: 1),
                  ],
                  if (missing != null) ...[
                    const SizedBox(height: 10),
                    Text(missing!, style: const TextStyle(color: AppColors.coralRed)),
                  ],
                ],
              ),
            ),
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(ctx, false),
              child: const Text('Batal'),
            ),
            ElevatedButton(
              onPressed: () {
                final empty = questions.where((q) {
                  final v = q.hasOptions ? (choices[q.id] ?? '') : textCtrls[q.id]!.text.trim();
                  return q.isMandatory && v.isEmpty;
                });
                if (empty.isNotEmpty) {
                  setDlg(() => missing = 'Mohon lengkapi pertanyaan yang bertanda *.');
                  return;
                }
                Navigator.pop(ctx, true);
              },
              child: const Text('Kirim'),
            ),
          ],
        ),
      ),
    );

    final responses = <int, List<String>>{
      for (final q in questions)
        q.id: [q.hasOptions ? (choices[q.id] ?? '') : textCtrls[q.id]!.text.trim()],
    };
    for (final c in textCtrls.values) {
      c.dispose();
    }
    if (ok != true) return;

    final sent = await widget.controller.repo.submitSurvey(
      survey: survey,
      sections: sections,
      responses: responses,
    );
    final summary = responses.values.expand((v) => v).where((v) => v.isNotEmpty).join(' • ');
    final prefs = await SharedPreferences.getInstance();
    final existing = prefs.getStringList(_storageKey) ?? [];
    existing.add(
      jsonEncode({
        'title': survey.name,
        'answer': summary,
        'note': sent ? 'Terkirim' : 'Belum terkirim',
        'time': DateTime.now().toIso8601String().substring(0, 16).replaceFirst('T', ' '),
      }),
    );
    await prefs.setStringList(_storageKey, existing);
    await widget.controller.repo.addNotification(
      title: sent ? 'Survei terkirim' : 'Survei tersimpan, belum terkirim',
      body: sent
          ? 'Jawaban Anda untuk "${survey.name}" telah tercatat di server.'
          : 'Jawaban untuk "${survey.name}" tersimpan di perangkat dan akan dikirim ulang saat Anda sudah masuk dan terhubung internet.',
    );
    await _loadResponses();
    if (mounted) setState(() => _tabIndex = 1);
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
    if (_loading) return const Center(child: CircularProgressIndicator());
    if (_error != null) {
      return Center(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Text(_error!, style: const TextStyle(color: AppColors.coralRed)),
            TextButton(onPressed: _loadSurveys, child: const Text('Coba lagi')),
          ],
        ),
      );
    }
    if (_surveys.isEmpty) {
      return const Center(
        child: Text('Belum ada survei.', style: TextStyle(color: AppColors.textMuted)),
      );
    }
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
                    s.name,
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
