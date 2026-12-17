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

  static const List<String> _statuses = [
    'Open',
    'Validated',
    'Resolved',
    'Declined',
  ];

  @override
  void initState() {
    super.initState();
    _tabController = TabController(length: _statuses.length, vsync: this);
    _load();
  }

  Future<void> _load() async {
    final data = await widget.repo.fetchReports();
    if (mounted) {
      setState(() {
        _items = data;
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
        bottom: TabBar(
          controller: _tabController,
          isScrollable: true,
          indicatorColor: AppColors.coralRed,
          tabs: _statuses.map((s) => Tab(text: s)).toList(),
        ),
      ),
      body: _loading
          ? const Center(child: CircularProgressIndicator())
          : TabBarView(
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
                      ),
                    );
                  },
                );
              }).toList(),
            ),
    );
  }
}
