import 'package:material_ui/material_ui.dart';
import '../../core/data/lapor_repository.dart';
import '../../core/state/app_controller.dart';
import '../../core/theme/app_theme.dart';
import '../../core/widgets/cms_comments.dart';
import '../../core/widgets/cms_like_button.dart';
import '../../core/widgets/cms_banner_card.dart';
import '../../core/widgets/lapor_shell.dart';

class InformationScreen extends StatefulWidget {
  final AppController controller;

  const InformationScreen({super.key, required this.controller});

  @override
  State<InformationScreen> createState() => _InformationScreenState();
}

class _InformationScreenState extends State<InformationScreen> {
  CmsNode? _root;
  CmsNode? _activeSubgroup;
  int _selectedTabIndex = 0;
  String _query = '';
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    final data = await widget.controller.repo.fetchInfoContent(
      languageId: widget.controller.languageId,
    );
    if (mounted) {
      setState(() {
        _root = data;
        _loading = false;
      });
    }
  }

  List<CmsNode> get _tabs => _root?.childs ?? [];

  List<CmsNode> get _visibleNodes {
    if (_activeSubgroup != null) {
      final list = _activeSubgroup!.childs;
      if (_query.trim().isEmpty) return list;
      return list
          .where((e) => e.contentName.toLowerCase().contains(_query.toLowerCase()))
          .toList();
    }
    if (_tabs.isEmpty) return [];
    final safeIdx = _selectedTabIndex.clamp(0, _tabs.length - 1);
    final currentTab = _tabs[safeIdx];
    final items = currentTab.childs.isNotEmpty ? currentTab.childs : [currentTab];
    if (_query.trim().isEmpty) return items;
    final q = _query.toLowerCase();
    return items.where((e) => e.contentName.toLowerCase().contains(q)).toList();
  }

  @override
  Widget build(BuildContext context) {
    return LaporInnerScaffold(
      controller: widget.controller,
      title: widget.controller.tr('Get Information', 'Mendapatkan informasi'),
      body: _loading
          ? const Center(child: CircularProgressIndicator())
          : Column(
              children: [
                if (_tabs.isNotEmpty && _activeSubgroup == null)
                  Padding(
                    padding: const EdgeInsets.only(top: 6, bottom: 8),
                    child: LaporSegmentedTabs(
                      tabs: _tabs.map((t) => t.contentName).toList(),
                      selectedIndex: _selectedTabIndex,
                      scrollable: true,
                      onSelected: (idx) => setState(() => _selectedTabIndex = idx),
                    ),
                  ),
                if (_activeSubgroup != null)
                  Align(
                    alignment: Alignment.centerLeft,
                    child: TextButton.icon(
                      onPressed: () => setState(() => _activeSubgroup = null),
                      icon: const Icon(Icons.arrow_back, size: 18),
                      label: Text('Kembali (${_activeSubgroup!.contentName})'),
                    ),
                  ),
                Padding(
                  padding: const EdgeInsets.fromLTRB(16, 4, 16, 12),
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
                  child: ListView.builder(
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
                    ? 'Informasi edukasi TBC.'
                    : node.plainDescription,
                style: const TextStyle(fontSize: 14.5, height: 1.6),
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
