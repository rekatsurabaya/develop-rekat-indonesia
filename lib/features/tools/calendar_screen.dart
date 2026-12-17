import 'dart:convert';
import 'package:material_ui/material_ui.dart';
import 'package:shared_preferences/shared_preferences.dart';
import '../../core/theme/app_theme.dart';

class CalendarScreen extends StatefulWidget {
  const CalendarScreen({super.key});

  @override
  State<CalendarScreen> createState() => _CalendarScreenState();
}

class _CalendarScreenState extends State<CalendarScreen> {
  static const String _storageKey = 'lapor_tbc_reminders';
  List<Map<String, dynamic>> _reminders = [];

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    final prefs = await SharedPreferences.getInstance();
    final raw = prefs.getStringList(_storageKey) ?? [];
    if (mounted) {
      setState(() {
        _reminders = raw
            .map((e) => jsonDecode(e) as Map<String, dynamic>)
            .toList();
      });
    }
  }

  Future<void> _save() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setStringList(
      _storageKey,
      _reminders.map((e) => jsonEncode(e)).toList(),
    );
  }

  Future<void> _addReminder() async {
    final titleCtrl = TextEditingController();
    TimeOfDay selectedTime = const TimeOfDay(hour: 8, minute: 0);

    final added = await showDialog<bool>(
      context: context,
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, setDialogState) => AlertDialog(
          title: const Text('Tambah Pengingat Obat / Kontrol'),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              TextField(
                controller: titleCtrl,
                decoration: const InputDecoration(
                  labelText: 'Nama Pengingat (mis. Minum OAT)',
                ),
              ),
              const SizedBox(height: 12),
              ListTile(
                contentPadding: EdgeInsets.zero,
                title: const Text('Waktu Pengingat'),
                trailing: TextButton(
                  onPressed: () async {
                    final t = await showTimePicker(
                      context: ctx,
                      initialTime: selectedTime,
                    );
                    if (t != null) {
                      setDialogState(() => selectedTime = t);
                    }
                  },
                  child: Text(selectedTime.format(ctx)),
                ),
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
              child: const Text('Simpan'),
            ),
          ],
        ),
      ),
    );

    if (added == true && titleCtrl.text.trim().isNotEmpty) {
      setState(() {
        _reminders.add({
          'title': titleCtrl.text.trim(),
          'time': '${selectedTime.hour.toString().padLeft(2, '0')}:${selectedTime.minute.toString().padLeft(2, '0')}',
          'active': true,
        });
      });
      await _save();
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Kalender & Pengingat Obat')),
      floatingActionButton: FloatingActionButton(
        backgroundColor: AppColors.coralRed,
        onPressed: _addReminder,
        child: const Icon(Icons.add, color: AppColors.white),
      ),
      body: _reminders.isEmpty
          ? const Center(
              child: Text(
                'Belum ada pengingat minum obat atau jadwal kontrol.\nTekan + untuk menambah.',
                textAlign: TextAlign.center,
                style: TextStyle(color: AppColors.textMuted),
              ),
            )
          : ListView.separated(
              padding: const EdgeInsets.all(16),
              itemCount: _reminders.length,
              separatorBuilder: (_, _) => const SizedBox(height: 10),
              itemBuilder: (_, idx) {
                final r = _reminders[idx];
                return Card(
                  child: SwitchListTile(
                    activeThumbColor: AppColors.coralRed,
                    title: Text(r['title']?.toString() ?? ''),
                    subtitle: Text(
                      'Pukul ${r['time']}',
                      style: const TextStyle(color: AppColors.textMuted),
                    ),
                    value: r['active'] == true,
                    onChanged: (v) async {
                      setState(() => _reminders[idx]['active'] = v);
                      await _save();
                    },
                  ),
                );
              },
            ),
    );
  }
}
