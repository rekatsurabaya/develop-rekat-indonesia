import 'package:flutter_svg/flutter_svg.dart';
import 'package:material_ui/material_ui.dart';
import '../state/app_controller.dart';
import '../theme/app_theme.dart';

class LaporInnerScaffold extends StatelessWidget {
  final AppController controller;
  final String title;
  final Widget body;
  final bool showBottomNav;

  const LaporInnerScaffold({
    super.key,
    required this.controller,
    required this.title,
    required this.body,
    this.showBottomNav = true,
  });

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;
    final bgColor = isDark ? AppColors.darkBg : AppColors.pageBg;

    return Scaffold(
      backgroundColor: bgColor,
      appBar: AppBar(
        backgroundColor: bgColor,
        elevation: 0,
        leading: IconButton(
          icon: const Icon(Icons.arrow_back_ios_new, color: AppColors.coralRed, size: 20),
          onPressed: controller.goBack,
        ),
        title: Text(
          title,
          style: TextStyle(
            color: isDark ? AppColors.white : AppColors.textDark,
            fontSize: 20,
            fontWeight: FontWeight.w600,
          ),
        ),
        centerTitle: true,
        actions: [
          IconButton(
            tooltip: 'Beranda',
            onPressed: () => controller.navigateTo(AppRoute.home),
            icon: SvgPicture.asset(
              'assets/icons/home.svg',
              width: 22,
              height: 22,
              colorFilter: const ColorFilter.mode(AppColors.coralRed, BlendMode.srcIn),
            ),
          ),
          const SizedBox(width: 4),
        ],
      ),
      body: body,
      bottomNavigationBar: showBottomNav ? _BottomNavBar(controller: controller) : null,
    );
  }
}

class _BottomNavBar extends StatelessWidget {
  final AppController controller;

  const _BottomNavBar({required this.controller});

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;
    final barBg = isDark ? AppColors.darkSurface : AppColors.white;

    return Container(
      height: 60,
      decoration: BoxDecoration(
        color: barBg,
        boxShadow: [
          BoxShadow(
            color: Colors.black.withValues(alpha: 0.06),
            blurRadius: 8,
            offset: const Offset(0, -2),
          ),
        ],
      ),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceAround,
        children: [
          _navItem(
            asset: 'assets/icons/rights.svg',
            active: controller.currentRoute == AppRoute.rights,
            tooltip: 'Kenali Hak Anda',
            onTap: () => controller.navigateTo(AppRoute.rights),
          ),
          _navItem(
            asset: 'assets/icons/info.svg',
            active: controller.currentRoute == AppRoute.info,
            tooltip: 'Mendapatkan informasi',
            onTap: () => controller.navigateTo(AppRoute.info),
          ),
          _navItem(
            asset: 'assets/icons/map.svg',
            active: controller.currentRoute == AppRoute.access,
            tooltip: 'Dapatkan Akses',
            onTap: () => controller.navigateTo(AppRoute.access),
          ),
          PopupMenuButton<AppRoute>(
            tooltip: 'Menu lainnya',
            offset: const Offset(0, -210),
            color: isDark ? AppColors.darkSurface : AppColors.white,
            surfaceTintColor: Colors.transparent,
            shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(10)),
            onSelected: controller.navigateTo,
            icon: SvgPicture.asset(
              'assets/icons/more.svg',
              width: 22,
              height: 22,
              colorFilter: const ColorFilter.mode(AppColors.toscaGreen, BlendMode.srcIn),
            ),
            itemBuilder: (context) => [
              _popupItem(
                value: AppRoute.connected,
                asset: 'assets/icons/chat.svg',
                color: AppColors.toscaGreen,
                label: controller.tr('Get Connected', 'Terhubung'),
              ),
              _popupItem(
                value: AppRoute.report,
                asset: 'assets/icons/report.svg',
                color: AppColors.toscaGreen,
                label: controller.tr('Get Involved', 'LAPOR'),
              ),
              _popupItem(
                value: AppRoute.survey,
                asset: 'assets/icons/survey.svg',
                color: AppColors.toscaGreen,
                label: 'Survei',
              ),
              _popupItem(
                value: AppRoute.settings,
                asset: '',
                iconData: Icons.settings,
                color: AppColors.coralRed,
                label: 'Pengaturan',
              ),
            ],
          ),
        ],
      ),
    );
  }

  Widget _navItem({
    required String asset,
    required bool active,
    required String tooltip,
    required VoidCallback onTap,
  }) {
    return IconButton(
      tooltip: tooltip,
      onPressed: onTap,
      icon: SvgPicture.asset(
        asset,
        width: 26,
        height: 26,
        colorFilter: ColorFilter.mode(
          active ? AppColors.coralRed : AppColors.toscaGreen,
          BlendMode.srcIn,
        ),
      ),
    );
  }

  PopupMenuItem<AppRoute> _popupItem({
    required AppRoute value,
    required String asset,
    IconData? iconData,
    required Color color,
    required String label,
  }) {
    return PopupMenuItem<AppRoute>(
      value: value,
      child: Row(
        children: [
          if (iconData != null)
            Icon(iconData, color: color, size: 22)
          else
            SvgPicture.asset(
              asset,
              width: 22,
              height: 22,
              colorFilter: ColorFilter.mode(color, BlendMode.srcIn),
            ),
          const SizedBox(width: 14),
          Text(
            label,
            style: const TextStyle(fontSize: 15, fontWeight: FontWeight.w500),
          ),
        ],
      ),
    );
  }
}

/// Reusable pill segmented tab selector matching original Lapor TBC UI
class LaporSegmentedTabs extends StatelessWidget {
  final List<String> tabs;
  final int selectedIndex;
  final ValueChanged<int> onSelected;
  final bool scrollable;

  const LaporSegmentedTabs({
    super.key,
    required this.tabs,
    required this.selectedIndex,
    required this.onSelected,
    this.scrollable = false,
  });

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;
    if (scrollable) {
      return SizedBox(
        height: 44,
        child: ListView.separated(
          scrollDirection: Axis.horizontal,
          padding: const EdgeInsets.symmetric(horizontal: 16),
          itemCount: tabs.length,
          separatorBuilder: (_, _) => const SizedBox(width: 10),
          itemBuilder: (_, idx) => _buildTab(idx, isDark, expand: false),
        ),
      );
    }

    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 16),
      child: Row(
        children: List.generate(
          tabs.length,
          (idx) => Expanded(child: _buildTab(idx, isDark, expand: true)),
        ),
      ),
    );
  }

  Widget _buildTab(int idx, bool isDark, {required bool expand}) {
    final selected = idx == selectedIndex;
    return GestureDetector(
      onTap: () => onSelected(idx),
      child: Container(
        padding: EdgeInsets.symmetric(horizontal: expand ? 8 : 18, vertical: 10),
        alignment: Alignment.center,
        decoration: BoxDecoration(
          color: selected ? AppColors.coralRed : Colors.transparent,
          borderRadius: BorderRadius.circular(10),
        ),
        child: Text(
          tabs[idx],
          maxLines: 1,
          overflow: TextOverflow.ellipsis,
          style: TextStyle(
            fontSize: 14,
            fontWeight: FontWeight.w600,
            color: selected
                ? AppColors.white
                : (isDark ? AppColors.darkMuted : AppColors.textMuted),
          ),
        ),
      ),
    );
  }
}
