import 'package:material_ui/material_ui.dart';
import '../../core/state/app_controller.dart';
import '../../core/theme/app_theme.dart';
import '../../core/widgets/lapor_shell.dart';
import 'register_screen.dart';

class LoginScreen extends StatefulWidget {
  final AppController controller;

  const LoginScreen({super.key, required this.controller});

  @override
  State<LoginScreen> createState() => _LoginScreenState();
}

class _LoginScreenState extends State<LoginScreen> {
  final _userCtrl = TextEditingController();
  final _passCtrl = TextEditingController();
  bool _obscure = true;
  bool _loading = false;

  Future<void> _openRegister() async {
    await Navigator.of(context).push(
      MaterialPageRoute(
        builder: (_) => RegisterScreen(
          repo: widget.controller.repo,
          onRegistered: () async {
            await widget.controller.refreshSession();
            widget.controller.navigateTo(AppRoute.home);
          },
        ),
      ),
    );
  }

  Future<void> _submit() async {
    if (_userCtrl.text.trim().isEmpty) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Masukkan Nama Pengguna terlebih dahulu.')),
      );
      return;
    }
    setState(() => _loading = true);
    final username = _userCtrl.text.trim();
    final password = _passCtrl.text;
    var ok = true;
    if (password.trim().isNotEmpty) {
      ok = await widget.controller.repo.login(
        username: username,
        password: password,
      );
    } else {
      await widget.controller.repo.saveSession(
        username: username,
        role: 'Pengguna',
      );
    }

    if (!ok) {
      if (mounted) {
        setState(() => _loading = false);
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Nama pengguna atau kata sandi salah.')),
        );
      }
      return;
    }

    await widget.controller.refreshSession();
    if (mounted) {
      setState(() => _loading = false);
      widget.controller.navigateTo(AppRoute.home);
    }
  }

  @override
  void dispose() {
    _userCtrl.dispose();
    _passCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return LaporInnerScaffold(
      controller: widget.controller,
      title: 'Masuk',
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          Card(
            child: Padding(
              padding: const EdgeInsets.fromLTRB(16, 16, 16, 20),
              child: TextField(
                controller: _userCtrl,
                decoration: const InputDecoration(
                  labelText: 'Masukkan Nama Pengguna',
                  floatingLabelBehavior: FloatingLabelBehavior.always,
                  border: UnderlineInputBorder(),
                  enabledBorder: UnderlineInputBorder(
                    borderSide: BorderSide(color: AppColors.borderLight),
                  ),
                  filled: false,
                ),
              ),
            ),
          ),
          const SizedBox(height: 16),
          Card(
            child: Padding(
              padding: const EdgeInsets.fromLTRB(16, 16, 16, 20),
              child: TextField(
                controller: _passCtrl,
                obscureText: _obscure,
                decoration: InputDecoration(
                  labelText: 'Masukkan Kata Sandi',
                  floatingLabelBehavior: FloatingLabelBehavior.always,
                  border: const UnderlineInputBorder(),
                  enabledBorder: const UnderlineInputBorder(
                    borderSide: BorderSide(color: AppColors.borderLight),
                  ),
                  filled: false,
                  suffixIcon: IconButton(
                    icon: Icon(
                      _obscure ? Icons.visibility_off : Icons.visibility,
                      color: AppColors.textDark,
                    ),
                    onPressed: () => setState(() => _obscure = !_obscure),
                  ),
                ),
              ),
            ),
          ),
          const SizedBox(height: 28),
          Center(
            child: SizedBox(
              width: 190,
              child: ElevatedButton(
                onPressed: _loading ? null : _submit,
                child: Text(
                  _loading ? 'Memproses...' : 'Masuk',
                  style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w600),
                ),
              ),
            ),
          ),
          const SizedBox(height: 8),
          Center(
            child: TextButton(
              onPressed: _openRegister,
              child: const Text(
                'Belum punya akun? Daftar',
                style: TextStyle(color: AppColors.coralRed, fontWeight: FontWeight.w600),
              ),
            ),
          ),
          Align(
            alignment: Alignment.centerRight,
            child: TextButton(
              onPressed: () {
                ScaffoldMessenger.of(context).showSnackBar(
                  const SnackBar(
                    content: Text('Reset kata sandi dapat diproses via server staging/email terdaftar.'),
                  ),
                );
              },
              child: const Text(
                'Forgot Password?',
                style: TextStyle(color: AppColors.textDark),
              ),
            ),
          ),
        ],
      ),
    );
  }
}
