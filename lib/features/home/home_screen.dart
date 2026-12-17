import 'package:flutter_svg/flutter_svg.dart';
import 'package:material_ui/material_ui.dart';
import '../../core/state/app_controller.dart';
import '../../core/theme/app_theme.dart';

class HomeScreen extends StatelessWidget {
  final AppController controller;

  const HomeScreen({super.key, required this.controller});

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;
    final bgColor = isDark ? AppColors.darkBg : AppColors.lightBg;

    final cards = [
      _HomeMenuItem(
        route: AppRoute.rights,
        svgAsset: 'assets/icons/rights.svg',
        title: controller.tr('Get To Know Your Rights', 'Kenali Hak Anda'),
        tourDesc:
            'Modul yang mengarahkan Anda pada hak-hak orang yang terkena TB dan kewajiban serta tanggung jawab Negara dan Aktor Non-Negara.',
      ),
      _HomeMenuItem(
        route: AppRoute.info,
        svgAsset: 'assets/icons/info.svg',
        title: controller.tr('Get Information', 'Mendapatkan informasi'),
        tourDesc:
            'Akses informasi dasar TB, TB pada anak, pembaruan terbaru Stop TB Partnership, dan petisi komunitas.',
      ),
      _HomeMenuItem(
        route: AppRoute.access,
        svgAsset: 'assets/icons/map.svg',
        title: controller.tr('Get Access', 'Dapatkan Akses'),
        tourDesc:
            'Temukan lokasi fasilitas kesehatan & pusat layanan TB (DOT) terdekat di seluruh Indonesia melalui peta interaktif.',
      ),
      _HomeMenuItem(
        route: AppRoute.connected,
        svgAsset: 'assets/icons/chat.svg',
        title: controller.tr('Get Connected', 'Terhubung'),
        tourDesc:
            'Terhubung melalui Forum diskusi komunitas TB, Teman sebaya, serta kontak pendamping.',
      ),
      _HomeMenuItem(
        route: AppRoute.report,
        svgAsset: 'assets/icons/report.svg',
        title: controller.tr('Get Involved', 'LAPOR'),
        tourDesc:
            'Laporkan hambatan akses layanan, keluhan enabler, stigma dan diskriminasi, maupun layanan kesehatan mental.',
      ),
      _HomeMenuItem(
        route: AppRoute.survey,
        svgAsset: 'assets/icons/survey.svg',
        title: 'Survei',
        tourDesc:
            'Ikuti survei komunitas seperti pelaporan stok obat kurang dan umpan balik kualitas aplikasi.',
      ),
    ];

    return Scaffold(
      backgroundColor: bgColor,
      body: Stack(
        children: [
          SafeArea(
            child: Column(
              children: [
                // Top Header matching 04_home_main.png (perfectly centered logo)
                Padding(
                  padding: const EdgeInsets.fromLTRB(8, 8, 8, 4),
                  child: SizedBox(
                    height: 70,
                    child: Stack(
                      alignment: Alignment.center,
                      children: [
                        Center(
                          child: Row(
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              Image.asset(
                                'assets/images/rekat_logo.png',
                                height: 50,
                                fit: BoxFit.contain,
                              ),
                              const SizedBox(width: 8),
                              Text(
                                'rekatindonesia',
                                style: TextStyle(
                                  fontSize: 16,
                                  fontWeight: FontWeight.bold,
                                  color: isDark
                                      ? AppColors.white
                                      : AppColors.textDark,
                                ),
                              ),
                            ],
                          ),
                        ),
                        Row(
                          mainAxisAlignment: MainAxisAlignment.spaceBetween,
                          children: [
                            IconButton(
                              tooltip: 'Pengaturan',
                              icon: Icon(
                                Icons.menu,
                                color: isDark ? AppColors.white : AppColors.textMuted,
                              ),
                              onPressed: () =>
                                  controller.navigateTo(AppRoute.settings),
                            ),
                            Row(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                IconButton(
                                  tooltip: 'Panduan Aplikasi',
                                  icon: Icon(
                                    Icons.smart_display_outlined,
                                    color: isDark
                                        ? AppColors.white
                                        : AppColors.textMuted,
                                    size: 22,
                                  ),
                                  onPressed: controller.startTour,
                                ),
                                IconButton(
                                  tooltip: 'Notifikasi',
                                  icon: Icon(
                                    Icons.notifications,
                                    color: isDark
                                        ? AppColors.white
                                        : AppColors.textMuted,
                                    size: 22,
                                  ),
                                  onPressed: () => controller
                                      .navigateTo(AppRoute.notifications),
                                ),
                              ],
                            ),
                          ],
                        ),
                      ],
                    ),
                  ),
                ),
                // 2x3 Grid of 6 White Cards
                Expanded(
                  child: GridView.builder(
                    padding: const EdgeInsets.fromLTRB(22, 12, 22, 16),
                    itemCount: cards.length,
                    gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                      crossAxisCount: 2,
                      crossAxisSpacing: 16,
                      mainAxisSpacing: 16,
                      childAspectRatio: 1.04,
                    ),
                    itemBuilder: (context, idx) {
                      final item = cards[idx];
                      final highlighted =
                          controller.isTourOpen && controller.tourStep == idx;
                      return _HomeCard(
                        item: item,
                        isDark: isDark,
                        highlighted: highlighted,
                        onTap: () => controller.navigateTo(item.route),
                      );
                    },
                  ),
                ),
              ],
            ),
          ),
          if (controller.isTourOpen)
            _TourOverlay(
              step: controller.tourStep,
              item: cards[controller.tourStep],
              onNext: controller.nextTourStep,
              onPrev: controller.prevTourStep,
              onClose: controller.closeTour,
            ),
        ],
      ),
    );
  }
}

class _HomeMenuItem {
  final AppRoute route;
  final String svgAsset;
  final String title;
  final String tourDesc;

  const _HomeMenuItem({
    required this.route,
    required this.svgAsset,
    required this.title,
    required this.tourDesc,
  });
}

class _HomeCard extends StatelessWidget {
  final _HomeMenuItem item;
  final bool isDark;
  final bool highlighted;
  final VoidCallback onTap;

  const _HomeCard({
    required this.item,
    required this.isDark,
    required this.highlighted,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    return Material(
      color: isDark ? AppColors.darkSurface : AppColors.white,
      borderRadius: BorderRadius.circular(14),
      elevation: highlighted ? 10 : 2,
      shadowColor: Colors.black.withValues(alpha: 0.09),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(14),
        child: Container(
          padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 16),
          decoration: highlighted
              ? BoxDecoration(
                  borderRadius: BorderRadius.circular(14),
                  border: Border.all(color: AppColors.coralRed, width: 2.2),
                )
              : null,
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              SvgPicture.asset(
                item.svgAsset,
                width: 48,
                height: 48,
                colorFilter: const ColorFilter.mode(
                  AppColors.coralRed,
                  BlendMode.srcIn,
                ),
              ),
              const SizedBox(height: 18),
              Text(
                item.title,
                textAlign: TextAlign.center,
                maxLines: 2,
                overflow: TextOverflow.ellipsis,
                style: TextStyle(
                  fontSize: 15,
                  fontWeight: FontWeight.w500,
                  color: isDark ? AppColors.white : AppColors.textDark,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _TourOverlay extends StatelessWidget {
  final int step;
  final _HomeMenuItem item;
  final VoidCallback onNext;
  final VoidCallback onPrev;
  final VoidCallback onClose;

  const _TourOverlay({
    required this.step,
    required this.item,
    required this.onNext,
    required this.onPrev,
    required this.onClose,
  });

  @override
  Widget build(BuildContext context) {
    return Container(
      color: Colors.black.withValues(alpha: 0.68),
      padding: const EdgeInsets.symmetric(horizontal: 24),
      child: Center(
        child: Stack(
          clipBehavior: Clip.none,
          children: [
            Container(
              width: double.infinity,
              padding: const EdgeInsets.fromLTRB(20, 26, 20, 16),
              decoration: BoxDecoration(
                color: AppColors.white,
                borderRadius: BorderRadius.circular(10),
              ),
              child: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Row(
                    children: [
                      Expanded(
                        child: Text(
                          item.title,
                          style: const TextStyle(
                            color: AppColors.coralRed,
                            fontWeight: FontWeight.bold,
                            fontSize: 15,
                          ),
                        ),
                      ),
                      GestureDetector(
                        onTap: onClose,
                        child: const Icon(Icons.close, color: AppColors.textMuted),
                      ),
                    ],
                  ),
                  const SizedBox(height: 10),
                  Text(
                    item.tourDesc,
                    style: const TextStyle(
                      color: AppColors.textDark,
                      fontSize: 14,
                      height: 1.45,
                    ),
                  ),
                  const SizedBox(height: 18),
                  Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      IconButton(
                        onPressed: step > 0 ? onPrev : null,
                        icon: Icon(
                          Icons.arrow_back,
                          color: step > 0 ? AppColors.textDark : AppColors.borderLight,
                        ),
                      ),
                      Row(
                        children: List.generate(
                          6,
                          (i) => Container(
                            width: 8,
                            height: 8,
                            margin: const EdgeInsets.symmetric(horizontal: 4),
                            decoration: BoxDecoration(
                              shape: BoxShape.circle,
                              color: i == step
                                  ? AppColors.coralRed
                                  : AppColors.borderLight,
                            ),
                          ),
                        ),
                      ),
                      IconButton(
                        onPressed: onNext,
                        icon: Icon(
                          step == 5 ? Icons.check : Icons.arrow_forward,
                          color: AppColors.textDark,
                        ),
                      ),
                    ],
                  ),
                ],
              ),
            ),
            Positioned(
              left: -10,
              top: -12,
              child: CircleAvatar(
                radius: 14,
                backgroundColor: AppColors.coralRed,
                child: Text(
                  '${step + 1}',
                  style: const TextStyle(
                    color: AppColors.white,
                    fontSize: 12,
                    fontWeight: FontWeight.bold,
                  ),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
