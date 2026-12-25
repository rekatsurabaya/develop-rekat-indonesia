import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/core/state/app_controller.dart';
import 'package:lapor_tbc_flutter/features/auth/login_screen.dart';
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

  testWidgets('menampilkan form login', (tester) async {
    await pumpScreen(tester, (c) => LoginScreen(controller: c), repo: repo);
    expect(find.text('Masukkan Nama Pengguna'), findsOneWidget);
    expect(find.text('Masukkan Kata Sandi'), findsOneWidget);
    expect(find.widgetWithText(ElevatedButton, 'Masuk'), findsOneWidget);
    expect(find.text('Forgot Password?'), findsOneWidget);
    expect(find.text('Belum punya akun? Daftar'), findsOneWidget);
  });

  testWidgets('validasi nama kosong menampilkan snackbar', (tester) async {
    await pumpScreen(tester, (c) => LoginScreen(controller: c), repo: repo);
    await tester.tap(find.widgetWithText(ElevatedButton, 'Masuk'));
    await tester.pump();
    expect(find.text('Masukkan Nama Pengguna terlebih dahulu.'), findsOneWidget);
  });

  testWidgets('toggle visibility kata sandi', (tester) async {
    await pumpScreen(tester, (c) => LoginScreen(controller: c), repo: repo);
    expect(find.byIcon(Icons.visibility_off), findsOneWidget);
    await tester.tap(find.byIcon(Icons.visibility_off));
    await tester.pump();
    expect(find.byIcon(Icons.visibility), findsOneWidget);
  });

  testWidgets('kata sandi kosong ditolak tanpa memanggil server', (tester) async {
    await pumpScreen(tester, (c) => LoginScreen(controller: c), repo: repo);

    await tester.enterText(find.byType(TextField).first, 'budi');
    await tester.tap(find.widgetWithText(ElevatedButton, 'Masuk'));
    await tester.pump();

    expect(find.text('Masukkan Kata Sandi terlebih dahulu.'), findsOneWidget);
    verifyNever(() => repo.login(
          username: any(named: 'username'),
          password: any(named: 'password'),
        ));
  });

  testWidgets('login berhasil kembali ke home', (tester) async {
    when(() => repo.login(
          username: any(named: 'username'),
          password: any(named: 'password'),
        )).thenAnswer((_) async => true);
    when(() => repo.getSession()).thenAnswer((_) async => {'username': 'budi'});

    final controller =
        await pumpScreen(tester, (c) => LoginScreen(controller: c), repo: repo);

    await tester.enterText(find.byType(TextField).at(0), 'budi');
    await tester.enterText(find.byType(TextField).at(1), 'rahasia');
    await tester.tap(find.widgetWithText(ElevatedButton, 'Masuk'));
    await tester.pumpAndSettle();

    verify(() => repo.login(username: 'budi', password: 'rahasia')).called(1);
    expect(controller.currentRoute, AppRoute.home);
  });

  testWidgets('login gagal menampilkan pesan dan tetap di layar login', (tester) async {
    when(() => repo.login(
          username: any(named: 'username'),
          password: any(named: 'password'),
        )).thenAnswer((_) async => false);

    await pumpScreen(tester, (c) => LoginScreen(controller: c), repo: repo);

    await tester.enterText(find.byType(TextField).at(0), 'budi');
    await tester.enterText(find.byType(TextField).at(1), 'salah');
    await tester.tap(find.widgetWithText(ElevatedButton, 'Masuk'));
    await tester.pumpAndSettle();

    expect(find.text('Nama pengguna atau kata sandi salah.'), findsOneWidget);
    verifyNever(() => repo.getSession());
  });

  testWidgets('tombol daftar membuka RegisterScreen', (tester) async {
    await pumpScreen(tester, (c) => LoginScreen(controller: c), repo: repo);

    await tester.tap(find.text('Belum punya akun? Daftar'));
    await tester.pumpAndSettle();

    expect(find.text('Daftar Akun Baru'), findsOneWidget);
  });

  testWidgets('forgot password memanggil server dan menampilkan hasil', (tester) async {
    when(() => repo.forgotPassword(any())).thenAnswer((_) async => null);
    await pumpScreen(tester, (c) => LoginScreen(controller: c), repo: repo);

    await tester.tap(find.text('Forgot Password?'));
    await tester.pumpAndSettle();
    expect(find.text('Lupa kata sandi'), findsOneWidget);

    await tester.enterText(find.widgetWithText(TextField, 'Nama pengguna'), 'budi');
    await tester.tap(find.widgetWithText(ElevatedButton, 'Kirim'));
    await tester.pumpAndSettle();

    verify(() => repo.forgotPassword('budi')).called(1);
    expect(find.textContaining('Kata sandi baru telah dikirim'), findsOneWidget);
  });

  testWidgets('forgot password menampilkan error server', (tester) async {
    when(() => repo.forgotPassword(any()))
        .thenAnswer((_) async => 'Nama pengguna tidak ditemukan.');
    await pumpScreen(tester, (c) => LoginScreen(controller: c), repo: repo);

    await tester.tap(find.text('Forgot Password?'));
    await tester.pumpAndSettle();
    await tester.enterText(find.widgetWithText(TextField, 'Nama pengguna'), 'tidakada');
    await tester.tap(find.widgetWithText(ElevatedButton, 'Kirim'));
    await tester.pumpAndSettle();

    expect(find.text('Nama pengguna tidak ditemukan.'), findsOneWidget);
  });
}
