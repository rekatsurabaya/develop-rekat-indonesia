import 'package:material_ui/material_ui.dart';
import 'package:url_launcher/url_launcher.dart';
import '../../core/state/app_controller.dart';
import '../../core/theme/app_theme.dart';
import '../../core/widgets/lapor_shell.dart';

class ForumScreen extends StatefulWidget {
  final AppController controller;

  const ForumScreen({super.key, required this.controller});

  @override
  State<ForumScreen> createState() => _ForumScreenState();
}

class _ForumScreenState extends State<ForumScreen> {
  int _tabIndex = 0; // 0 = Forum, 1 = Teman sebaya, 2 = Pengguna
  String _query = '';

  static const List<Map<String, dynamic>> _forumGroups = [
    {
      'title': 'Kelompok Diskusi Hak Asasi Manusia',
      'icon': Icons.chat,
      'msgs': [
        {'sender': 'Moderator HAM', 'text': 'Silakan berdiskusi mengenai hak pasien TBC di layanan kesehatan.'},
      ],
    },
    {
      'title': 'Jaringan Komunitas TB Nasional',
      'icon': Icons.groups,
      'msgs': [
        {'sender': 'POP TB Indonesia', 'text': 'Selamat datang di Jaringan Komunitas TB Nasional.'},
      ],
    },
    {
      'title': 'Lapor TBC Training',
      'icon': Icons.person,
      'msgs': [
        {'sender': 'Tim Pelatih', 'text': 'Gunakan grup ini untuk latihan penggunaan fitur Terhubung.'},
      ],
    },
  ];

  static const List<Map<String, String>> _peers = [
    {'name': 'Pendamping Pasien - Jakarta', 'status': 'Aktif'},
    {'name': 'Paralegal Komunitas - Jawa Barat', 'status': 'Aktif'},
    {'name': 'Kader Penyintas TBC - Jawa Timur', 'status': 'Aktif'},
  ];

  static const List<Map<String, String>> _users = [
    {'name': 'Admin Lapor TBC', 'status': 'Hotline WhatsApp Resmi'},
    {'name': 'Konselor Psikososial', 'status': 'Tersedia'},
  ];

  void _openChatRoom(String title, List<Map<String, String>> initialMsgs) {
    final msgCtrl = TextEditingController();
    final msgs = List<Map<String, String>>.from(initialMsgs);

    showModalBottomSheet(
      context: context,
      isScrollControlled: true,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(18)),
      ),
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, setSheet) => Padding(
          padding: EdgeInsets.only(bottom: MediaQuery.of(ctx).viewInsets.bottom),
          child: SizedBox(
            height: 460,
            child: Column(
              children: [
                Padding(
                  padding: const EdgeInsets.all(14),
                  child: Row(
                    children: [
                      Expanded(
                        child: Text(
                          title,
                          style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16),
                        ),
                      ),
                      TextButton.icon(
                        onPressed: () => launchUrl(
                          Uri.parse(widget.controller.repo.api.config.whatsappHotlineUrl),
                          mode: LaunchMode.externalApplication,
                        ),
                        icon: const Icon(Icons.support_agent, color: AppColors.coralRed),
                        label: const Text('WA Hotline'),
                      ),
                    ],
                  ),
                ),
                const Divider(height: 1),
                Expanded(
                  child: ListView.builder(
                    padding: const EdgeInsets.all(14),
                    itemCount: msgs.length,
                    itemBuilder: (_, idx) {
                      final m = msgs[idx];
                      final isMe = m['sender'] == 'Anda';
                      return Align(
                        alignment: isMe ? Alignment.centerRight : Alignment.centerLeft,
                        child: Container(
                          margin: const EdgeInsets.only(bottom: 8),
                          padding: const EdgeInsets.all(10),
                          decoration: BoxDecoration(
                            color: isMe ? AppColors.coralRed : AppColors.pillBg,
                            borderRadius: BorderRadius.circular(10),
                          ),
                          child: Text(
                            '${m['sender']}: ${m['text']}',
                            style: TextStyle(
                              color: isMe ? AppColors.white : AppColors.textDark,
                            ),
                          ),
                        ),
                      );
                    },
                  ),
                ),
                Padding(
                  padding: const EdgeInsets.all(12),
                  child: Row(
                    children: [
                      Expanded(
                        child: TextField(
                          controller: msgCtrl,
                          decoration: const InputDecoration(hintText: 'Tulis pesan...'),
                        ),
                      ),
                      const SizedBox(width: 8),
                      IconButton.filled(
                        style: IconButton.styleFrom(backgroundColor: AppColors.coralRed),
                        icon: const Icon(Icons.send, color: AppColors.white),
                        onPressed: () {
                          if (msgCtrl.text.trim().isEmpty) return;
                          setSheet(() {
                            msgs.add({'sender': 'Anda', 'text': msgCtrl.text.trim()});
                            msgCtrl.clear();
                          });
                        },
                      ),
                    ],
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return LaporInnerScaffold(
      controller: widget.controller,
      title: widget.controller.tr('Get Connected', 'Terhubung'),
      body: Column(
        children: [
          const SizedBox(height: 6),
          LaporSegmentedTabs(
            tabs: const ['Forum', 'Teman sebaya', 'Pengguna'],
            selectedIndex: _tabIndex,
            onSelected: (i) => setState(() => _tabIndex = i),
          ),
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 12, 16, 10),
            child: TextField(
              decoration: InputDecoration(
                hintText: 'Search anything here',
                border: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(12),
                  borderSide: const BorderSide(color: AppColors.borderLight),
                ),
                suffixIcon: const Icon(Icons.search, color: AppColors.textMuted),
              ),
              onChanged: (v) => setState(() => _query = v),
            ),
          ),
          Expanded(
            child: _tabIndex == 0
                ? _buildForumList()
                : _tabIndex == 1
                    ? _buildPeopleList(_peers)
                    : _buildPeopleList(_users),
          ),
        ],
      ),
    );
  }

  Widget _buildForumList() {
    final items = _forumGroups
        .where((g) => (g['title'] as String).toLowerCase().contains(_query.toLowerCase()))
        .toList();
    return ListView.separated(
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 4),
      itemCount: items.length,
      separatorBuilder: (_, _) => const SizedBox(height: 10),
      itemBuilder: (context, idx) {
        final g = items[idx];
        return Card(
          child: ListTile(
            contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
            leading: CircleAvatar(
              backgroundColor: AppColors.coralRed,
              child: Icon(g['icon'] as IconData, color: AppColors.white, size: 20),
            ),
            title: Text(
              g['title'] as String,
              style: const TextStyle(fontSize: 15, fontWeight: FontWeight.w500),
            ),
            trailing: const Icon(Icons.chat_bubble, color: AppColors.textMuted),
            onTap: () => _openChatRoom(
              g['title'] as String,
              List<Map<String, String>>.from(g['msgs'] as List),
            ),
          ),
        );
      },
    );
  }

  Widget _buildPeopleList(List<Map<String, String>> list) {
    final items = list
        .where((p) => p['name']!.toLowerCase().contains(_query.toLowerCase()))
        .toList();
    return ListView.separated(
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 4),
      itemCount: items.length,
      separatorBuilder: (_, _) => const SizedBox(height: 10),
      itemBuilder: (context, idx) {
        final p = items[idx];
        return Card(
          child: ListTile(
            leading: const CircleAvatar(
              backgroundColor: AppColors.coralRed,
              child: Icon(Icons.person, color: AppColors.white),
            ),
            title: Text(p['name']!),
            subtitle: Text(p['status']!),
            trailing: const Icon(Icons.chat_bubble, color: AppColors.textMuted),
            onTap: () => _openChatRoom(p['name']!, [
              {'sender': p['name']!, 'text': 'Halo, ada yang bisa kami bantu hari ini?'},
            ]),
          ),
        );
      },
    );
  }
}
