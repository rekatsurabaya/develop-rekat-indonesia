import 'package:flutter_svg/flutter_svg.dart';
import 'package:material_ui/material_ui.dart';
import '../../core/data/lapor_repository.dart';
import '../../core/state/app_controller.dart';
import '../../core/theme/app_theme.dart';
import '../../core/widgets/lapor_shell.dart';

class NotificationsScreen extends StatefulWidget {
  final AppController controller;

  const NotificationsScreen({super.key, required this.controller});

  @override
  State<NotificationsScreen> createState() => _NotificationsScreenState();
}

class _NotificationsScreenState extends State<NotificationsScreen> {
  List<NotificationItem> _notifications = [];
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    final items = await widget.controller.repo.fetchNotifications();
    if (mounted) {
      setState(() {
        _notifications = items;
        _loading = false;
      });
    }
  }

  Future<void> _openNotification(NotificationItem item) async {
    if (!item.read) {
      await widget.controller.repo.markNotificationRead(item.id);
      await _load();
    }
  }

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;
    return LaporInnerScaffold(
      controller: widget.controller,
      title: 'notifikasi',
      body: _loading
          ? const Center(child: CircularProgressIndicator())
          : _notifications.isEmpty
              ? _buildEmptyState(isDark)
              : _buildList(isDark),
    );
  }

  Widget _buildEmptyState(bool isDark) {
    return Center(
      child: Padding(
        padding: const EdgeInsets.all(32),
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            SvgPicture.asset(
              'assets/icons/notification_empty.svg',
              width: 240,
              height: 240,
            ),
            const SizedBox(height: 28),
            Text(
              'Tidak Ada Notifikasi Baru',
              textAlign: TextAlign.center,
              style: TextStyle(
                fontSize: 20,
                fontWeight: FontWeight.w500,
                color: isDark ? AppColors.white : AppColors.textDark,
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildList(bool isDark) {
    return ListView.separated(
      padding: const EdgeInsets.all(16),
      itemCount: _notifications.length,
      separatorBuilder: (_, _) => const SizedBox(height: 10),
      itemBuilder: (context, idx) {
        final item = _notifications[idx];
        return Card(
          color: isDark ? AppColors.darkSurface : AppColors.white,
          child: ListTile(
            leading: Icon(
              item.read ? Icons.notifications_none : Icons.notifications_active,
              color: item.read ? AppColors.textMuted : AppColors.coralRed,
            ),
            title: Text(
              item.title,
              style: TextStyle(
                fontWeight: item.read ? FontWeight.w500 : FontWeight.w700,
                color: isDark ? AppColors.white : AppColors.textDark,
              ),
            ),
            subtitle: Text('${item.body}\n${item.createdAt}'),
            isThreeLine: true,
            onTap: () => _openNotification(item),
          ),
        );
      },
    );
  }
}
