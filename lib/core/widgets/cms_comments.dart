import 'package:material_ui/material_ui.dart';
import '../data/lapor_repository.dart';
import '../theme/app_theme.dart';

/// Daftar komentar + kolom kirim komentar untuk satu konten CMS.
class CmsComments extends StatefulWidget {
  final LaporRepository repo;
  final CmsNode node;

  const CmsComments({super.key, required this.repo, required this.node});

  @override
  State<CmsComments> createState() => _CmsCommentsState();
}

class _CmsCommentsState extends State<CmsComments> {
  final _ctrl = TextEditingController();
  List<CmsComment> _comments = const [];
  bool _loading = true;
  bool _sending = false;

  @override
  void initState() {
    super.initState();
    _load();
  }

  @override
  void dispose() {
    _ctrl.dispose();
    super.dispose();
  }

  Future<void> _load() async {
    final list = await widget.repo.fetchComments(widget.node);
    if (!mounted) return;
    setState(() {
      _comments = list;
      _loading = false;
    });
  }

  Future<void> _send() async {
    final text = _ctrl.text;
    setState(() => _sending = true);
    final error = await widget.repo.addComment(node: widget.node, comment: text);
    if (!mounted) return;
    setState(() => _sending = false);
    if (error != null) {
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(error)));
      return;
    }
    _ctrl.clear();
    setState(() => _loading = true);
    await _load();
  }

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        const Text('Komentar', style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold)),
        const SizedBox(height: 8),
        if (_loading)
          const Padding(
            padding: EdgeInsets.symmetric(vertical: 12),
            child: Center(child: CircularProgressIndicator(strokeWidth: 2)),
          )
        else if (_comments.isEmpty)
          const Padding(
            padding: EdgeInsets.symmetric(vertical: 8),
            child: Text('Belum ada komentar.', style: TextStyle(color: AppColors.textMuted)),
          )
        else
          for (final c in _comments)
            ListTile(
              contentPadding: EdgeInsets.zero,
              dense: true,
              leading: const CircleAvatar(radius: 14, child: Icon(Icons.person, size: 16)),
              title: Text(c.userName, style: const TextStyle(fontWeight: FontWeight.w600)),
              subtitle: Text(c.comment),
            ),
        const SizedBox(height: 8),
        Row(
          children: [
            Expanded(
              child: TextField(
                controller: _ctrl,
                minLines: 1,
                maxLines: 3,
                decoration: const InputDecoration(
                  hintText: 'Tulis komentar...',
                  isDense: true,
                ),
              ),
            ),
            IconButton(
              tooltip: 'Kirim komentar',
              onPressed: _sending ? null : _send,
              icon: const Icon(Icons.send, color: AppColors.coralRed),
            ),
          ],
        ),
      ],
    );
  }
}
