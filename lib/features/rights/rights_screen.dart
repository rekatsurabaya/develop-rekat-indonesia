import 'package:material_ui/material_ui.dart';
import 'package:url_launcher/url_launcher.dart';
import '../../core/data/lapor_repository.dart';
import '../../core/state/app_controller.dart';
import '../../core/theme/app_theme.dart';
import '../../core/widgets/cms_comments.dart';
import '../../core/widgets/cms_like_button.dart';
import '../../core/widgets/cms_banner_card.dart';
import '../../core/widgets/lapor_shell.dart';

class RightsScreen extends StatefulWidget {
  final AppController controller;

  const RightsScreen({super.key, required this.controller});

  @override
  State<RightsScreen> createState() => _RightsScreenState();
}

class _RightsScreenState extends State<RightsScreen> {
  CmsNode? _root;
  CmsNode? _activeSubgroup;
  String _query = '';
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    final data = await widget.controller.repo.fetchRightsContent(
      languageId: widget.controller.languageId,
    );
    if (mounted) {
      setState(() {
        _root = data;
        _loading = false;
      });
    }
  }

  List<CmsNode> get _visibleNodes {
    final list = _activeSubgroup != null
        ? _activeSubgroup!.childs
        : (_root?.childs ?? []);
    if (_query.trim().isEmpty) return list;
    final q = _query.toLowerCase();
    return list.where((n) => n.contentName.toLowerCase().contains(q)).toList();
  }

  @override
  Widget build(BuildContext context) {
    final title = _activeSubgroup?.contentName ??
        widget.controller.tr('Get To Know Your Rights', 'Kenali Hak Anda');

    return LaporInnerScaffold(
      controller: widget.controller,
      title: title,
      body: Column(
        children: [
          if (_activeSubgroup != null)
            Align(
              alignment: Alignment.centerLeft,
              child: TextButton.icon(
                onPressed: () => setState(() => _activeSubgroup = null),
                icon: const Icon(Icons.arrow_back, size: 18),
                label: const Text('Kembali ke Daftar Hak'),
              ),
            ),
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 8, 16, 12),
            child: TextField(
              decoration: InputDecoration(
                hintText: 'Cari',
                filled: true,
                fillColor: Theme.of(context).brightness == Brightness.dark
                    ? AppColors.darkSurface
                    : AppColors.pillBg,
                border: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(10),
                  borderSide: BorderSide.none,
                ),
                enabledBorder: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(10),
                  borderSide: BorderSide.none,
                ),
                suffixIcon: const Icon(Icons.search, color: AppColors.textDark),
              ),
              onChanged: (v) => setState(() => _query = v),
            ),
          ),
          Expanded(
            child: _loading
                ? const Center(child: CircularProgressIndicator())
                : ListView.builder(
                    padding: const EdgeInsets.symmetric(horizontal: 16),
                    itemCount: _visibleNodes.length,
                    itemBuilder: (context, idx) {
                      final node = _visibleNodes[idx];
                      return CmsBannerCard(
                        title: node.contentName,
                        imageUrl: node.logoUrl,
                        likes: node.totalLikes,
                        onTap: () {
                          if (node.childs.isNotEmpty) {
                            setState(() => _activeSubgroup = node);
                          } else {
                            _openArticle(node);
                          }
                        },
                      );
                    },
                  ),
          ),
        ],
      ),
    );
  }

  void _openArticle(CmsNode node) {
    showModalBottomSheet(
      context: context,
      isScrollControlled: true,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(20)),
      ),
      builder: (_) => DraggableScrollableSheet(
        expand: false,
        initialChildSize: 0.72,
        maxChildSize: 0.92,
        builder: (_, sc) => Padding(
          padding: const EdgeInsets.all(20),
          child: ListView(
            controller: sc,
            children: [
              Text(
                node.contentName,
                style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
              ),
              CmsLikeButton(repo: widget.controller.repo, node: node),
              const SizedBox(height: 4),
              Text(
                node.plainDescription.isEmpty
                    ? 'Konten hak pasien TBC.'
                    : node.plainDescription,
                style: const TextStyle(fontSize: 14.5, height: 1.6),
              ),
              const SizedBox(height: 16),
              ElevatedButton.icon(
                onPressed: () => launchUrl(
                  Uri.parse(
                    'https://stoptb.org/assets/documents/communities/FINAL%20Declaration%20on%20the%20Right%20of%20People%20Affected%20by%20TB%2013.05.2019.pdf',
                  ),
                  mode: LaunchMode.externalApplication,
                ),
                icon: const Icon(Icons.picture_as_pdf),
                label: const Text('Buka Dokumen Deklarasi Hak TB'),
              ),
              const Divider(height: 32),
              CmsComments(repo: widget.controller.repo, node: node),
            ],
          ),
        ),
      ),
    );
  }
}
