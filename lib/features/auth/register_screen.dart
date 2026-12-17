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
  final _phoneCtrl = TextEditingController();
  final _emailCtrl = TextEditingController();
  final _passCtrl = TextEditingController();
  String _role = 'Orang Terdampak TBC';
  bool _agreeTos = true;
  bool _submitting = false;

  static const List<String> _roles = [
    'Orang Terdampak TBC',
    'Keluarga / Pendamping',
    'Kader / Pekerja Kesehatan',
    'Masyarakat Umum',
  ];

  Future<void> _register() async {
    if (!_formKey.currentState!.validate()) return;
    if (!_agreeTos) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Setujui Syarat & Ketentuan terlebih dahulu.')),
      );
      return;
    }
    setState(() => _submitting = true);
    try {
      await widget.repo.api.post(
        'user/addApplicant',
        data: {
          'communityId': widget.repo.api.config.communityId,
          'nickName': _nameCtrl.text.trim(),
          'mobileNumber': _phoneCtrl.text.trim(),
          'email': _emailCtrl.text.trim(),
          'password': _passCtrl.text,
          'userType': _role,
        },
      );
    } catch (_) {
      // Staging / offline fallback
    }
    await widget.repo.saveSession(
      username: _nameCtrl.text.trim(),
      role: _role,
    );
    if (mounted) {
      setState(() => _submitting = false);
      Navigator.of(context).pop();
      widget.onRegistered();
    }
  }

  @override
  void dispose() {
    _nameCtrl.dispose();
    _phoneCtrl.dispose();
    _emailCtrl.dispose();
    _passCtrl.dispose();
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
                labelText: 'Nama Lengkap / Nama Panggilan',
                prefixIcon: Icon(Icons.person_outline),
              ),
              validator: (v) =>
                  (v == null || v.trim().isEmpty) ? 'Nama wajib diisi' : null,
            ),
            const SizedBox(height: 12),
            TextFormField(
              controller: _phoneCtrl,
              keyboardType: TextInputType.phone,
              decoration: const InputDecoration(
                labelText: 'Nomor HP / WhatsApp',
                prefixIcon: Icon(Icons.phone_outlined),
              ),
              validator: (v) =>
                  (v == null || v.trim().length < 8) ? 'Nomor HP tidak valid' : null,
            ),
            const SizedBox(height: 12),
            TextFormField(
              controller: _emailCtrl,
              keyboardType: TextInputType.emailAddress,
              decoration: const InputDecoration(
                labelText: 'Email (Opsional)',
                prefixIcon: Icon(Icons.email_outlined),
              ),
            ),
            const SizedBox(height: 12),
            DropdownButtonFormField<String>(
              initialValue: _role,
              decoration: const InputDecoration(
                labelText: 'Peran Anda',
                prefixIcon: Icon(Icons.badge_outlined),
              ),
              items: _roles
                  .map((r) => DropdownMenuItem(value: r, child: Text(r)))
                  .toList(),
              onChanged: (v) {
                if (v != null) setState(() => _role = v);
              },
            ),
            const SizedBox(height: 12),
            TextFormField(
              controller: _passCtrl,
              obscureText: true,
              decoration: const InputDecoration(
                labelText: 'Kata Sandi',
                prefixIcon: Icon(Icons.lock_outline),
              ),
              validator: (v) =>
                  (v == null || v.length < 6) ? 'Minimal 6 karakter' : null,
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
