import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/core/config/env_config.dart';
import 'package:lapor_tbc_flutter/core/network/api_client.dart';
import 'package:lapor_tbc_flutter/core/state/app_controller.dart';
import 'package:lapor_tbc_flutter/features/profile/profile_screen.dart';
import 'package:material_ui/material_ui.dart';
import 'package:mocktail/mocktail.dart';

import '../helpers/pump.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  late MockLaporRepository repo;

  setUp(() {
    repo = buildRepo();
    registerFallbackValues();
  });

  group('SettingsScreen', () {
    testWidgets('menampilkan seluruh baris pengaturan', (tester) async {
      when(() => repo.getSession()).thenAnswer((_) async => null);
      await pumpScreen(tester, (c) => SettingsScreen(controller: c), repo: repo);

      expect(find.text('Profil pengguna'), findsOneWidget);
      expect(find.text('Masuk pengguna'), findsOneWidget);
      expect(find.text('Kalender & Pengingat Obat'), findsOneWidget);
      expect(find.text('Syarat dan Ketentuan'), findsOneWidget);
      expect(find.text('Mengatur ulang'), findsOneWidget);
      expect(find.text('V: 1.0.10'), findsOneWidget);
    });

    testWidgets('baris kalender membuka CalendarScreen', (tester) async {
      when(() => repo.getSession()).thenAnswer((_) async => null);
      await pumpScreen(tester, (c) => SettingsScreen(controller: c), repo: repo);

      await tester.tap(find.text('Kalender & Pengingat Obat'));
      await tester.pumpAndSettle();

      expect(
        find.text('Belum ada pengingat minum obat atau jadwal kontrol.\nTekan + untuk menambah.'),
        findsOneWidget,
      );
    });

    testWidgets('menampilkan username bila ada sesi', (tester) async {
      when(() => repo.getSession()).thenAnswer(
          (_) async => {'username': 'budi', 'role': 'Pengguna'});
      final controller =
          await pumpScreen(tester, (c) => SettingsScreen(controller: c), repo: repo);
      await controller.refreshSession();
      await tester.pump();

      expect(find.text('Akun: budi'), findsOneWidget);
    });

    testWidgets('expand bahasa lalu pilih English', (tester) async {
      when(() => repo.getSession()).thenAnswer((_) async => null);
      final controller =
          await pumpScreen(tester, (c) => SettingsScreen(controller: c), repo: repo);

      await tester.tap(find.text('Ubah bahasa'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('English (United States)'));
      await tester.pump();
      expect(controller.languageId, 1);
    });

    testWidgets('expand tema lalu pilih tema gelap', (tester) async {
      when(() => repo.getSession()).thenAnswer((_) async => null);
      final controller =
          await pumpScreen(tester, (c) => SettingsScreen(controller: c), repo: repo);

      await tester.tap(find.text('Beralih tema'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Tema Gelap'));
      await tester.pump();
      expect(controller.isDarkMode, isTrue);
    });

    testWidgets('dialog syarat dan ketentuan dibuka', (tester) async {
      when(() => repo.getSession()).thenAnswer((_) async => null);
      await pumpScreen(tester, (c) => SettingsScreen(controller: c), repo: repo);

      await tester.tap(find.text('Syarat dan Ketentuan'));
      await tester.pumpAndSettle();
      expect(find.text('Tutup'), findsOneWidget);
      await tester.tap(find.text('Tutup'));
      await tester.pumpAndSettle();
    });

    testWidgets('reset mengembalikan bahasa dan tema', (tester) async {
      when(() => repo.getSession()).thenAnswer((_) async => null);
      final controller =
          await pumpScreen(tester, (c) => SettingsScreen(controller: c), repo: repo);

      controller.setLanguage(1);
      controller.toggleTheme(true);
      await tester.tap(find.text('Mengatur ulang'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Reset'));
      await tester.pumpAndSettle();

      expect(controller.languageId, 43);
      expect(controller.isDarkMode, isFalse);
    });

    testWidgets('hapus akun memanggil logout', (tester) async {
      when(() => repo.getSession()).thenAnswer((_) async => null);
      when(() => repo.clearSession()).thenAnswer((_) async {});
      final controller =
          await pumpScreen(tester, (c) => SettingsScreen(controller: c), repo: repo);

      await tester.tap(find.text('Hapus akun'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Hapus'));
      await tester.pumpAndSettle();

      verify(() => repo.clearSession()).called(1);
      expect(controller.session, isNull);
    });

    testWidgets('snackbar versi menampilkan mode staging', (tester) async {
      when(() => repo.getSession()).thenAnswer((_) async => null);
      when(() => repo.api).thenReturn(ApiClient(config: EnvConfig.staging));
      await pumpScreen(tester, (c) => SettingsScreen(controller: c), repo: repo);

      await tester.tap(find.text('V: 1.0.10'));
      await tester.pump();
      expect(find.textContaining('STAGING'), findsOneWidget);
    });

    testWidgets('muat ulang data menampilkan snackbar', (tester) async {
      when(() => repo.getSession()).thenAnswer((_) async => null);
      await pumpScreen(tester, (c) => SettingsScreen(controller: c), repo: repo);

      await tester.tap(find.text('Muat ulang data'));
      await tester.pump();
      expect(find.textContaining('berhasil dimuat ulang'), findsOneWidget);
    });

    testWidgets('profil pengguna membuka route profile', (tester) async {
      when(() => repo.getSession()).thenAnswer((_) async => null);
      final controller =
          await pumpScreen(tester, (c) => SettingsScreen(controller: c), repo: repo);

      await tester.tap(find.text('Profil pengguna'));
      await tester.pump();
      expect(controller.currentRoute, AppRoute.profile);
    });

    testWidgets('masuk pengguna membuka route login', (tester) async {
      when(() => repo.getSession()).thenAnswer((_) async => null);
      final controller =
          await pumpScreen(tester, (c) => SettingsScreen(controller: c), repo: repo);

      await tester.tap(find.text('Masuk pengguna'));
      await tester.pump();
      expect(controller.currentRoute, AppRoute.login);
    });
  });

  group('ProfileScreen', () {
    testWidgets('memuat nickname dari sesi dan menyimpan profil ke server', (tester) async {
      when(() => repo.getSession()).thenAnswer((_) async => null);
      when(() => repo.fetchProfile()).thenAnswer((_) async => null);
      when(() => repo.updateProfile(
            nickName: any(named: 'nickName'),
            firstName: any(named: 'firstName'),
            age: any(named: 'age'),
            avatar: any(named: 'avatar'),
          )).thenAnswer((_) async => null);

      final controller =
          await pumpScreen(tester, (c) => ProfileScreen(controller: c), repo: repo);
      controller.session = {'username': 'sari'};

      expect(find.text('Profil Pengguna'), findsOneWidget);
      expect(find.text('Pilih Avatar'), findsOneWidget);

      await tester.tap(find.text('Simpan Profil'));
      await tester.pumpAndSettle();

      verify(() => repo.updateProfile(
            nickName: any(named: 'nickName'),
            firstName: any(named: 'firstName'),
            age: any(named: 'age'),
            avatar: any(named: 'avatar'),
          )).called(1);
      expect(find.text('Profil pengguna disimpan.'), findsOneWidget);
    });

    testWidgets('error dari server ditampilkan, bukan "disimpan"', (tester) async {
      when(() => repo.getSession()).thenAnswer((_) async => null);
      when(() => repo.fetchProfile()).thenAnswer((_) async => null);
      when(() => repo.updateProfile(
            nickName: any(named: 'nickName'),
            firstName: any(named: 'firstName'),
            age: any(named: 'age'),
            avatar: any(named: 'avatar'),
          )).thenAnswer((_) async => 'Masuk atau daftar terlebih dahulu agar profil tersimpan di server.');

      await pumpScreen(tester, (c) => ProfileScreen(controller: c), repo: repo);
      await tester.tap(find.text('Simpan Profil'));
      await tester.pumpAndSettle();

      expect(find.textContaining('Masuk atau daftar terlebih dahulu'), findsOneWidget);
      expect(find.text('Profil pengguna disimpan.'), findsNothing);
    });

    testWidgets('profil dari server mengisi nickname dan nama', (tester) async {
      when(() => repo.getSession()).thenAnswer((_) async => null);
      when(() => repo.fetchProfile()).thenAnswer(
        (_) async => {'nickName': 'Budi Server', 'firstName': 'Budi Santoso'},
      );

      await pumpScreen(tester, (c) => ProfileScreen(controller: c), repo: repo);

      expect(find.text('Budi Server'), findsOneWidget);
      expect(find.text('Budi Santoso'), findsOneWidget);
    });

    testWidgets('memilih avatar dan umur', (tester) async {
      when(() => repo.getSession()).thenAnswer((_) async => null);
      when(() => repo.fetchProfile()).thenAnswer((_) async => null);
      await pumpScreen(tester, (c) => ProfileScreen(controller: c), repo: repo);

      await tester.tap(find.byType(GestureDetector).first);
      await tester.pump();

      await tester.tap(find.text('Umur*'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('< 18 tahun').last);
      await tester.pumpAndSettle();
      expect(find.text('< 18 tahun'), findsWidgets);
    });
  });
}
