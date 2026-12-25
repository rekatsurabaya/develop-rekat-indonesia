import 'package:material_ui/material_ui.dart';
import '../data/lapor_repository.dart';
import '../theme/app_theme.dart';

class CmsLikeButton extends StatefulWidget {
  final LaporRepository repo;
  final CmsNode node;

  const CmsLikeButton({super.key, required this.repo, required this.node});

  @override
  State<CmsLikeButton> createState() => _CmsLikeButtonState();
}

class _CmsLikeButtonState extends State<CmsLikeButton> {
  late int _likes = widget.node.totalLikes;
  bool _liked = false;
  bool _busy = false;

  Future<void> _toggle() async {
    final next = !_liked;
    setState(() => _busy = true);
    final error = await widget.repo.setContentLike(node: widget.node, like: next);
    if (!mounted) return;
    setState(() {
      _busy = false;
      if (error == null) {
        _liked = next;
        _likes += next ? 1 : -1;
      }
    });
    if (error != null) {
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(error)));
    }
  }

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        IconButton(
          tooltip: _liked ? 'Batal suka' : 'Suka',
          onPressed: _busy ? null : _toggle,
          icon: Icon(
            _liked ? Icons.favorite : Icons.favorite_border,
            color: AppColors.coralRed,
          ),
        ),
        Text('$_likes'),
      ],
    );
  }
}
