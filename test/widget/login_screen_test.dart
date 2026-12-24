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

  testWidgets('login berhasil menyimpan sesi dan kembali ke home', (tester) async {
    when(() => repo.saveSession(
          username: any(named: 'username'),
          role: any(named: 'role'),
        )).thenAnswer((_) async {});
    when(() => repo.getSession()).thenAnswer((_) async => {'username': 'budi'});

    final controller =
        await pumpScreen(tester, (c) => LoginScreen(controller: c), repo: repo);

    await tester.enterText(find.byType(TextField).first, 'budi');
    await tester.tap(find.widgetWithText(ElevatedButton, 'Masuk'));
    await tester.pumpAndSettle();

    verify(() => repo.saveSession(username: 'budi', role: 'Pengguna')).called(1);
    expect(controller.currentRoute, AppRoute.home);
  });

  testWidgets('tombol daftar membuka RegisterScreen', (tester) async {
    await pumpScreen(tester, (c) => LoginScreen(controller: c), repo: repo);

    await tester.tap(find.text('Belum punya akun? Daftar'));
    await tester.pumpAndSettle();

    expect(find.text('Daftar Akun Baru'), findsOneWidget);
  });

  testWidgets('forgot password menampilkan snackbar', (tester) async {
    await pumpScreen(tester, (c) => LoginScreen(controller: c), repo: repo);
    await tester.tap(find.text('Forgot Password?'));
    await tester.pump();
    expect(find.textContaining('Reset kata sandi'), findsOneWidget);
  });
}
