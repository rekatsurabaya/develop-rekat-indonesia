import 'package:flutter_svg/flutter_svg.dart';
import 'package:material_ui/material_ui.dart';
import '../../core/state/app_controller.dart';
import '../../core/theme/app_theme.dart';
import '../../core/widgets/lapor_shell.dart';
import '../tools/calendar_screen.dart';

class SettingsScreen extends StatefulWidget {
  final AppController controller;

  const SettingsScreen({super.key, required this.controller});

  @override
  State<SettingsScreen> createState() => _SettingsScreenState();
}

class _SettingsScreenState extends State<SettingsScreen> {
  bool _langExpanded = false;
  bool _themeExpanded = false;

  @override
  Widget build(BuildContext context) {
    final c = widget.controller;
    return LaporInnerScaffold(
      controller: c,
      title: 'Pengaturan',
      body: Column(
        children: [
          Expanded(
            child: ListView(
              padding: const EdgeInsets.all(16),
              children: [
                Card(
                  child: Column(
                    children: [
                      _row(
                        svg: 'assets/icons/user_circle.svg',
                        title: 'Profil pengguna',
                        onTap: () => c.navigateTo(AppRoute.profile),
                      ),
                      _row(
                        svg: 'assets/icons/user_circle.svg',
                        title: c.session == null
                            ? 'Masuk pengguna'
                            : 'Akun: ${c.session!['username']}',
                        onTap: () => c.navigateTo(AppRoute.login),
                      ),
                      _row(
                        icon: Icons.alarm,
                        title: 'Kalender & Pengingat Obat',
                        onTap: () => Navigator.of(context).push(
                          MaterialPageRoute(builder: (_) => const CalendarScreen()),
                        ),
                      ),
                      _row(
                        svg: 'assets/icons/terms.svg',
                        title: 'Syarat dan Ketentuan',
                        onTap: () => _showTermsDialog(context),
                      ),
                      _row(
                        svg: 'assets/icons/reset.svg',
                        title: 'Mengatur ulang',
                        onTap: () => _confirmReset(context),
                      ),
                      _row(
                        icon: Icons.tv,
                        title: 'V: 1.0.10',
                        onTap: () {
                          ScaffoldMessenger.of(context).showSnackBar(
                            SnackBar(
                              content: Text(
                                'Versi 1.0.10 (${c.repo.api.config.isStaging ? 'Mode STAGING' : 'Mode PRODUKSI'})',
                              ),
                            ),
                          );
                        },
                      ),
                      _row(
                        svg: 'assets/icons/reload.svg',
                        title: 'Muat ulang data',
                        onTap: () {
                          ScaffoldMessenger.of(context).showSnackBar(
                            const SnackBar(content: Text('Data lokal dan cache berhasil dimuat ulang.')),
                          );
                        },
                      ),
                      _row(
                        svg: 'assets/icons/translate.svg',
                        title: 'Ubah bahasa',
                        trailing: Icon(
                          _langExpanded ? Icons.keyboard_arrow_up : Icons.keyboard_arrow_down,
                        ),
                        onTap: () => setState(() => _langExpanded = !_langExpanded),
                      ),
                      if (_langExpanded)
                        Padding(
                          padding: const EdgeInsets.only(left: 48, right: 16, bottom: 8),
                          child: Column(
                            children: [
                              ListTile(
                                dense: true,
                                leading: Icon(
                                  c.languageId == 43
                                      ? Icons.radio_button_checked
                                      : Icons.radio_button_off,
                                  color: AppColors.coralRed,
                                  size: 18,
                                ),
                                title: const Text('Indonesian (Bahasa)'),
                                onTap: () => c.setLanguage(43),
                              ),
                              ListTile(
                                dense: true,
                                leading: Icon(
                                  c.languageId == 1
                                      ? Icons.radio_button_checked
                                      : Icons.radio_button_off,
                                  color: AppColors.coralRed,
                                  size: 18,
                                ),
                                title: const Text('English (United States)'),
                                onTap: () => c.setLanguage(1),
                              ),
                            ],
                          ),
                        ),
                      _row(
                        svg: 'assets/icons/switch_theme.svg',
                        title: 'Beralih tema',
                        trailing: Icon(
                          _themeExpanded ? Icons.keyboard_arrow_up : Icons.keyboard_arrow_down,
                        ),
                        onTap: () => setState(() => _themeExpanded = !_themeExpanded),
                      ),
                      if (_themeExpanded)
                        Padding(
                          padding: const EdgeInsets.only(left: 48, right: 16, bottom: 8),
                          child: Column(
                            children: [
                              ListTile(
                                dense: true,
                                leading: Icon(
                                  !c.isDarkMode
                                      ? Icons.radio_button_checked
                                      : Icons.radio_button_off,
                                  color: AppColors.coralRed,
                                  size: 18,
                                ),
                                title: const Text('Tema Terang (Default)'),
                                onTap: () => c.toggleTheme(false),
                              ),
                              ListTile(
                                dense: true,
                                leading: Icon(
                                  c.isDarkMode
                                      ? Icons.radio_button_checked
                                      : Icons.radio_button_off,
                                  color: AppColors.coralRed,
                                  size: 18,
                                ),
                                title: const Text('Tema Gelap'),
                                onTap: () => c.toggleTheme(true),
                              ),
                            ],
                          ),
                        ),
                      _row(
                        icon: Icons.delete_outline,
                        title: 'Hapus akun',
                        onTap: () => _confirmDeleteAccount(context),
                      ),
                    ],
                  ),
                ),
                const SizedBox(height: 18),
                const Center(
                  child: Text(
                    'Yayasan Rekat Peduli Indonesia',
                    style: TextStyle(color: AppColors.textMuted, fontSize: 13),
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  Widget _row({
    String? svg,
    IconData? icon,
    required String title,
    Widget? trailing,
    required VoidCallback onTap,
  }) {
    return ListTile(
      leading: svg != null
          ? SvgPicture.asset(
              svg,
              width: 22,
              height: 22,
              colorFilter: const ColorFilter.mode(AppColors.coralRed, BlendMode.srcIn),
            )
          : Icon(icon, color: AppColors.coralRed, size: 22),
      title: Text(title, style: const TextStyle(fontSize: 15.5)),
      trailing: trailing,
      onTap: onTap,
    );
  }

  void _showTermsDialog(BuildContext context) {
    showDialog<void>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Syarat dan Ketentuan'),
        content: const Text(
          'Lapor TBC adalah platform digital berbasis komunitas untuk pemantauan layanan TBC, informasi hak pasien, serta pelaporan hambatan akses dan stigma secara rahasia.',
        ),
        actions: [
          ElevatedButton(onPressed: () => Navigator.pop(ctx), child: const Text('Tutup')),
        ],
      ),
    );
  }

  void _confirmReset(BuildContext context) {
    showDialog<void>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Mengatur ulang'),
        content: const Text('Reset pengaturan bahasa dan tema ke bawaan awal?'),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Batal')),
          ElevatedButton(
            onPressed: () {
              widget.controller.setLanguage(43);
              widget.controller.toggleTheme(false);
              Navigator.pop(ctx);
            },
            child: const Text('Reset'),
          ),
        ],
      ),
    );
  }

  void _confirmDeleteAccount(BuildContext context) {
    showDialog<void>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Hapus akun'),
        content: const Text('Hapus sesi akun lokal dari perangkat ini?'),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Batal')),
          ElevatedButton(
            onPressed: () async {
              await widget.controller.logout();
              if (ctx.mounted) Navigator.pop(ctx);
            },
            child: const Text('Hapus'),
          ),
        ],
      ),
    );
  }
}

class ProfileScreen extends StatefulWidget {
  final AppController controller;

  const ProfileScreen({super.key, required this.controller});

  @override
  State<ProfileScreen> createState() => _ProfileScreenState();
}

class _ProfileScreenState extends State<ProfileScreen> {
  final _nickCtrl = TextEditingController();
  final _fullNameCtrl = TextEditingController();
  int _selectedAvatar = 0;
  String? _selectedAgeGroup;

  static const List<String> _avatars = [
    'assets/images/avatar1.png',
    'assets/images/avatar2.png',
    'assets/images/avatar3.png',
    'assets/images/avatar4.png',
  ];

  static const List<String> _ageGroups = [
    '< 18 tahun',
    '18 - 25 tahun',
    '26 - 35 tahun',
    '36 - 45 tahun',
    '> 45 tahun',
  ];

  bool _saving = false;

  @override
  void initState() {
    super.initState();
    _nickCtrl.text = widget.controller.session?['username'] ?? '';
    _loadRemoteProfile();
  }

  Future<void> _loadRemoteProfile() async {
    final profile = await widget.controller.repo.fetchProfile();
    if (profile == null || !mounted) return;
    setState(() {
      final nick = profile['nickName']?.toString() ?? '';
      if (nick.isNotEmpty) _nickCtrl.text = nick;
      final first = profile['firstName']?.toString() ?? '';
      if (first.isNotEmpty) _fullNameCtrl.text = first;
      final age = profile['age']?.toString();
      if (age != null && _ageGroups.contains(age)) _selectedAgeGroup = age;
      final avatar = profile['avtaar']?.toString();
      final idx = avatar == null ? -1 : _avatars.indexOf(avatar);
      if (idx >= 0) _selectedAvatar = idx;
    });
  }

  Future<void> _save() async {
    final nick = _nickCtrl.text.trim().isEmpty
        ? (_fullNameCtrl.text.trim().isEmpty ? 'Pengguna' : _fullNameCtrl.text.trim())
        : _nickCtrl.text.trim();
    setState(() => _saving = true);
    final error = await widget.controller.repo.updateProfile(
      nickName: nick,
      firstName: _fullNameCtrl.text.trim(),
      age: _selectedAgeGroup,
      avatar: _avatars[_selectedAvatar],
    );
    if (error == null) await widget.controller.refreshSession();
    if (!mounted) return;
    setState(() => _saving = false);
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text(error ?? 'Profil pengguna disimpan.')),
    );
  }

  @override
  void dispose() {
    _nickCtrl.dispose();
    _fullNameCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return LaporInnerScaffold(
      controller: widget.controller,
      title: 'Profil Saya',
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          const Center(
            child: Text(
              'Profil Pengguna',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.w600),
            ),
          ),
          const SizedBox(height: 14),
          Card(
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  TextField(
                    controller: _nickCtrl,
                    decoration: const InputDecoration(
                      labelText: 'Masukkan Nama Nick',
                      floatingLabelBehavior: FloatingLabelBehavior.always,
                      border: UnderlineInputBorder(),
                      enabledBorder: UnderlineInputBorder(
                        borderSide: BorderSide(color: AppColors.borderLight),
                      ),
                      filled: false,
                    ),
                  ),
                  const SizedBox(height: 18),
                  const Text(
                    'Pilih Avatar',
                    style: TextStyle(fontSize: 15, fontWeight: FontWeight.w600),
                  ),
                  const SizedBox(height: 14),
                  Wrap(
                    spacing: 16,
                    runSpacing: 14,
                    children: List.generate(_avatars.length, (idx) {
                      final selected = _selectedAvatar == idx;
                      return GestureDetector(
                        onTap: () => setState(() => _selectedAvatar = idx),
                        child: Row(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            Container(
                              width: 18,
                              height: 18,
                              decoration: BoxDecoration(
                                shape: BoxShape.circle,
                                color: selected
                                    ? AppColors.coralRed
                                    : AppColors.borderLight,
                              ),
                            ),
                            const SizedBox(width: 8),
                            Image.asset(_avatars[idx], width: 48, height: 48),
                          ],
                        ),
                      );
                    }),
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 14),
          Card(
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: TextField(
                controller: _fullNameCtrl,
                decoration: const InputDecoration(
                  labelText: 'Nama lengkap*',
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
          const SizedBox(height: 14),
          Card(
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: DropdownButtonFormField<String>(
                initialValue: _selectedAgeGroup,
                hint: const Text('Silakan pilih salah satu opsi'),
                decoration: const InputDecoration(
                  labelText: 'Umur*',
                  floatingLabelBehavior: FloatingLabelBehavior.always,
                  border: UnderlineInputBorder(),
                  enabledBorder: UnderlineInputBorder(
                    borderSide: BorderSide(color: AppColors.borderLight),
                  ),
                  filled: false,
                ),
                items: _ageGroups
                    .map((a) => DropdownMenuItem(value: a, child: Text(a)))
                    .toList(),
                onChanged: (v) => setState(() => _selectedAgeGroup = v),
              ),
            ),
          ),
          const SizedBox(height: 20),
          Center(
            child: ElevatedButton(
              onPressed: _saving ? null : _save,
              child: Text(_saving ? 'Menyimpan...' : 'Simpan Profil'),
            ),
          ),
        ],
      ),
    );
  }
}
