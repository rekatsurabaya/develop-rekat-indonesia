import 'package:material_ui/material_ui.dart';
import '../../core/data/lapor_repository.dart';
import '../../core/theme/app_theme.dart';

class RegisterScreen extends StatefulWidget {
  final LaporRepository repo;
  final VoidCallback onRegistered;

  const RegisterScreen({
    super.key,
    required this.repo,
    required this.onRegistered,
  });

  @override
  State<RegisterScreen> createState() => _RegisterScreenState();
}

class _RegisterScreenState extends State<RegisterScreen> {
  final _formKey = GlobalKey<FormState>();
  final _nameCtrl = TextEditingController();
  bool _agreeTos = true;
  bool _submitting = false;

  Future<void> _register() async {
    if (!_formKey.currentState!.validate()) return;
    if (!_agreeTos) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Setujui Syarat & Ketentuan terlebih dahulu.')),
      );
      return;
    }
    setState(() => _submitting = true);
    final error = await widget.repo.registerApplicant(nickName: _nameCtrl.text.trim());
    if (!mounted) return;
    setState(() => _submitting = false);
    if (error != null) {
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(error)));
      return;
    }
    Navigator.of(context).pop();
    widget.onRegistered();
  }

  @override
  void dispose() {
    _nameCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Daftar Akun Baru')),
      body: Form(
        key: _formKey,
        child: ListView(
          padding: const EdgeInsets.all(20),
          children: [
            TextFormField(
              controller: _nameCtrl,
              decoration: const InputDecoration(
                labelText: 'Nama Panggilan',
                prefixIcon: Icon(Icons.person_outline),
              ),
              validator: (v) =>
                  (v == null || v.trim().isEmpty) ? 'Nama wajib diisi' : null,
            ),
            const SizedBox(height: 12),
            CheckboxListTile(
              value: _agreeTos,
              onChanged: (v) => setState(() => _agreeTos = v ?? false),
              activeColor: AppColors.coralRed,
              title: const Text(
                'Saya menyetujui Syarat & Ketentuan serta Kebijakan Privasi Lapor TBC.',
                style: TextStyle(fontSize: 13),
              ),
              controlAffinity: ListTileControlAffinity.leading,
              contentPadding: EdgeInsets.zero,
            ),
            const SizedBox(height: 16),
            ElevatedButton(
              onPressed: _submitting ? null : _register,
              child: Text(_submitting ? 'Mendaftarkan...' : 'Daftar Sekarang'),
            ),
          ],
        ),
      ),
    );
  }
}
