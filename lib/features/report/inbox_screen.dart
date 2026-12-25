import 'package:material_ui/material_ui.dart';
import '../../core/data/lapor_repository.dart';
import '../../core/theme/app_theme.dart';

class InboxScreen extends StatefulWidget {
  final LaporRepository repo;

  const InboxScreen({super.key, required this.repo});

  @override
  State<InboxScreen> createState() => _InboxScreenState();
}

class _InboxScreenState extends State<InboxScreen>
    with SingleTickerProviderStateMixin {
  late final TabController _tabController;
  List<ReportItem> _items = [];
  bool _loading = true;
  bool _fromServer = true;

  static const List<String> _statuses = LaporRepository.inboxStatuses;

  @override
  void initState() {
    super.initState();
    _tabController = TabController(length: _statuses.length, vsync: this);
    _load();
  }

  Future<void> _load() async {
    setState(() => _loading = true);
    final result = await widget.repo.fetchInbox();
    if (mounted) {
      setState(() {
        _items = result.items;
        _fromServer = result.fromServer;
        _loading = false;
      });
    }
  }

  @override
  void dispose() {
    _tabController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Kotak Masuk Laporan'),
        actions: [
          IconButton(
            tooltip: 'Muat ulang',
            icon: const Icon(Icons.refresh),
            onPressed: _load,
          ),
        ],
        bottom: TabBar(
          controller: _tabController,
          isScrollable: true,
          indicatorColor: AppColors.coralRed,
          tabs: _statuses.map((s) => Tab(text: s)).toList(),
        ),
      ),
      body: _loading
          ? const Center(child: CircularProgressIndicator())
          : Column(
              children: [
                if (!_fromServer)
                  Container(
                    width: double.infinity,
                    color: Colors.orange.shade100,
                    padding: const EdgeInsets.all(10),
                    child: const Text(
                      'Riwayat dari server tidak dapat dimuat. Menampilkan laporan di perangkat ini saja.',
                      style: TextStyle(color: AppColors.textDark, fontSize: 13),
                    ),
                  ),
                Expanded(
                  child: TabBarView(
              controller: _tabController,
              children: _statuses.map((status) {
                final filtered = _items
                    .where((i) => i.status.toLowerCase() == status.toLowerCase())
                    .toList();
                if (filtered.isEmpty) {
                  return Center(
                    child: Text(
                      'Tidak ada laporan berstatus $status.',
                      style: const TextStyle(color: AppColors.textMuted),
                    ),
                  );
                }
                return ListView.separated(
                  padding: const EdgeInsets.all(16),
                  itemCount: filtered.length,
                  separatorBuilder: (_, _) => const SizedBox(height: 10),
                  itemBuilder: (_, idx) {
                    final item = filtered[idx];
                    return Card(
                      child: ListTile(
                        title: Text(item.category, style: const TextStyle(fontWeight: FontWeight.bold)),
                        subtitle: Text(
                          '${item.facilityName} • ${item.region}\n${item.description}\n${item.createdAt}',
                          style: const TextStyle(color: AppColors.textMuted),
                        ),
                        isThreeLine: true,
                        trailing: item.syncStatus == SyncStatus.pendingSync
                            ? const Chip(label: Text('Belum terkirim'))
                            : null,
                      ),
                    );
                  },
                );
              }).toList(),
                  ),
                ),
              ],
            ),
    );
  }
}
