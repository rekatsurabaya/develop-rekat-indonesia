import 'package:material_ui/material_ui.dart';
import '../theme/app_theme.dart';

class CmsBannerCard extends StatelessWidget {
  final String title;
  final String? imageUrl;
  final int likes;
  final VoidCallback onTap;

  const CmsBannerCard({
    super.key,
    required this.title,
    required this.imageUrl,
    required this.likes,
    required this.onTap,
  });

  static const Set<String> _localCmsFiles = {
    'bkvybm1apqnhdfntlstk.jpg',
    'dz0dpjogx5ic3kzfg1nq.jpg',
    'ggsvb8dxxya0wf3ftvvg.jpg',
    'gnilkwzyf6dy0dcpeask.jpg',
    'grgvoto5kkygxhf70c02.jpg',
    'hvucyognxn35wbrvdbpv.jpg',
    'ixytaanify8mgvctpnqb.jpg',
    'j8fyuli4bety9y879pjb.jpg',
    'qbv5uuoz8lfrai7latyf.jpg',
    'scnszct6syg3nltuymod.jpg',
    'teyawbttzbenff089qmp.jpg',
    'th2g7ykft3mjt045jlb1.jpg',
    'urqufuyv8jpevvhxtwcl.jpg',
    'vhpps8f2vkn1y3xtluwq.jpg',
  };

  Widget _buildImage() {
    if (imageUrl != null && imageUrl!.isNotEmpty) {
      final fileName = imageUrl!.split('/').last;
      if (_localCmsFiles.contains(fileName)) {
        return Image.asset(
          'assets/images/cms/$fileName',
          fit: BoxFit.cover,
          width: double.infinity,
          height: double.infinity,
        );
      }
      return Image.network(
        imageUrl!,
        fit: BoxFit.cover,
        width: double.infinity,
        height: double.infinity,
        errorBuilder: (_, _, _) => Image.asset(
          'assets/images/cms_placeholder.jpg',
          fit: BoxFit.cover,
          width: double.infinity,
          height: double.infinity,
        ),
      );
    }
    return Image.asset(
      'assets/images/cms_placeholder.jpg',
      fit: BoxFit.cover,
      width: double.infinity,
      height: double.infinity,
    );
  }

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: Container(
        height: 155,
        margin: const EdgeInsets.only(bottom: 14),
        clipBehavior: Clip.antiAlias,
        decoration: BoxDecoration(
          borderRadius: BorderRadius.circular(14),
          color: AppColors.darkBg,
          boxShadow: [
            BoxShadow(
              color: Colors.black.withValues(alpha: 0.12),
              blurRadius: 8,
              offset: const Offset(0, 3),
            ),
          ],
        ),
        child: Stack(
          fit: StackFit.expand,
          children: [
            _buildImage(),
            Container(
              decoration: BoxDecoration(
                gradient: LinearGradient(
                  colors: [
                    Colors.black.withValues(alpha: 0.62),
                    Colors.black.withValues(alpha: 0.45),
                  ],
                  begin: Alignment.topCenter,
                  end: Alignment.bottomCenter,
                ),
              ),
            ),
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 16),
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  Text(
                    title,
                    textAlign: TextAlign.center,
                    maxLines: 3,
                    overflow: TextOverflow.ellipsis,
                    style: const TextStyle(
                      color: AppColors.white,
                      fontSize: 16.5,
                      fontWeight: FontWeight.w600,
                      height: 1.3,
                    ),
                  ),
                  const SizedBox(height: 10),
                  Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      const Icon(Icons.favorite, color: AppColors.white, size: 15),
                      const SizedBox(width: 5),
                      Text(
                        '$likes',
                        style: const TextStyle(
                          color: AppColors.white,
                          fontSize: 13,
                          fontWeight: FontWeight.w500,
                        ),
                      ),
                    ],
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}
