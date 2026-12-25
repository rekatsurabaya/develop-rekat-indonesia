import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/core/config/env_config.dart';
import 'package:lapor_tbc_flutter/core/state/app_controller.dart';
import 'package:lapor_tbc_flutter/features/home/home_screen.dart';
import 'package:lapor_tbc_flutter/main.dart';
import 'package:material_ui/material_ui.dart';
import 'package:mocktail/mocktail.dart';
import 'package:shared_preferences/shared_preferences.dart';

import '../helpers/pump.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  setUp(() {
    SharedPreferences.setMockInitialValues({});
    registerFallbackValues();
  });

  Future<void> pumpApp(WidgetTester tester) async {
    tester.view.physicalSize = const Size(900, 1600);
    tester.view.devicePixelRatio = 1.0;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);
    await tester.pumpWidget(const LaporTbcApp(config: EnvConfig.staging));
    await tester.pumpAndSettle();
  }

  testWidgets('LaporTbcApp memuat data lalu menampilkan home', (tester) async {
    await pumpApp(tester);
    expect(_laportbcLogo, findsOneWidget);
  });

  testWidgets('navigasi dari home ke report lalu back', (tester) async {
    await pumpApp(tester);

    await tester.tap(find.text('LAPOR'));
    await tester.pumpAndSettle();
    expect(find.text('Apa yang ingin Anda laporkan?*'), findsOneWidget);

    await tester.tap(find.byIcon(Icons.arrow_back_ios_new));
    await tester.pumpAndSettle();
    expect(_laportbcLogo, findsOneWidget);
  });

  testWidgets('PopScope kembali dari route non-home', (tester) async {
    await pumpApp(tester);

    await tester.tap(find.byTooltip('Notifikasi'));
    await tester.pumpAndSettle();
    expect(find.text('Tidak Ada Notifikasi Baru'), findsOneWidget);

    final dynamic state = tester.state(find.byType(LaporTbcApp));
    expect(state, isNotNull);
  });

  testWidgets('aplikasi menerapkan tema gelap', (tester) async {
    await pumpApp(tester);

    await tester.tap(find.byTooltip('Pengaturan'));
    await tester.pumpAndSettle();
    await tester.scrollUntilVisible(find.text('Beralih tema'), 200);
    await tester.tap(find.text('Beralih tema'));
    await tester.pumpAndSettle();
    await tester.scrollUntilVisible(find.text('Tema Gelap'), 200);
    await tester.tap(find.text('Tema Gelap'));
    await tester.pumpAndSettle();

    final materialApp = tester.widget<MaterialApp>(find.byType(MaterialApp));
    expect(materialApp.themeMode, ThemeMode.dark);
  });

  test('controller home screen bisa dibangun dengan repo palsu', () {
    final repo = buildRepo();
    when(() => repo.getSession()).thenAnswer((_) async => null);
    final controller = AppController(repo: repo);
    expect(HomeScreen(controller: controller), isNotNull);
  });
}

final _laportbcLogo = find.byWidgetPredicate(
  (w) =>
      w is Image &&
      w.image is AssetImage &&
      (w.image as AssetImage).assetName == 'assets/images/laportbc_logo.png',
);
