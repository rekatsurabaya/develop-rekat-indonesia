import 'package:flutter/widgets.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/core/config/env_config.dart';
import 'package:lapor_tbc_flutter/core/data/seed_loader.dart';
import 'package:lapor_tbc_flutter/main.dart';
import 'package:shared_preferences/shared_preferences.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  testWidgets('Beranda menampilkan 6 menu Lapor TBC asli', (tester) async {
    tester.view.physicalSize = const Size(800, 1340);
    tester.view.devicePixelRatio = 1.0;
    addTearDown(tester.view.resetPhysicalSize);

    SharedPreferences.setMockInitialValues({});
    await tester.pumpWidget(const LaporTbcApp(config: EnvConfig.staging));
    await tester.pumpAndSettle();

    expect(_laportbcLogo, findsOneWidget);
    expect(find.text('Kenali Hak Anda'), findsOneWidget);
    expect(find.text('Mendapatkan informasi'), findsOneWidget);
    expect(find.text('Dapatkan Akses'), findsOneWidget);
    expect(find.text('Terhubung'), findsOneWidget);
    expect(find.text('LAPOR'), findsOneWidget);
    expect(find.text('Survei'), findsOneWidget);

    // Buka menu LAPOR dan cek dropdown + tombol Kirim
    await tester.tap(find.text('LAPOR'));
    await tester.pumpAndSettle();
    expect(find.text('Laporan'), findsOneWidget);
    expect(find.text('Tanggapan'), findsOneWidget);
    expect(find.text('Apa yang ingin Anda laporkan?*'), findsOneWidget);
    expect(find.text('Kirim'), findsOneWidget);
  });

  test('SeedLoader loads Indonesian translations, CMS info, and 553 facilities', () async {
    final labels = await SeedLoader.loadTranslations();
    expect(labels['Get Involved'], 'LAPOR');
    expect(labels['Get Access'], 'Dapatkan Akses');

    final facilities = await SeedLoader.loadJsonList(
      'assets/seed/seed_getNearmeByCommunityId.json',
    );
    expect(facilities.length, 553);

    final cmsInfo = await SeedLoader.loadJsonMap('assets/seed/live_cms51_id.json');
    expect(cmsInfo['status'], 200);
  });
}

final _laportbcLogo = find.byWidgetPredicate(
  (w) =>
      w is Image &&
      w.image is AssetImage &&
      (w.image as AssetImage).assetName == 'assets/images/laportbc_logo.png',
);
