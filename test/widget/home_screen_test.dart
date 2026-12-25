import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/core/data/lapor_repository.dart';
import 'package:lapor_tbc_flutter/core/state/app_controller.dart';
import 'package:lapor_tbc_flutter/core/widgets/cms_banner_card.dart';
import 'package:lapor_tbc_flutter/features/home/home_screen.dart';
import 'package:material_ui/material_ui.dart';
import 'package:mocktail/mocktail.dart';

import '../helpers/fixtures.dart';
import '../helpers/pump.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  setUp(() {
    registerFallbackValues();
  });

  group('HomeScreen', () {
    testWidgets('menampilkan 6 menu dan header', (tester) async {
      final repo = buildRepo();
      when(() => repo.getSession()).thenAnswer((_) async => null);
      await pumpScreen(tester, (c) => HomeScreen(controller: c), repo: repo);

      expect(_laportbcLogo, findsOneWidget);
      expect(find.text('Kenali Hak Anda'), findsOneWidget);
      expect(find.text('Mendapatkan informasi'), findsOneWidget);
      expect(find.text('Dapatkan Akses'), findsOneWidget);
      expect(find.text('Terhubung'), findsOneWidget);
      expect(find.text('LAPOR'), findsOneWidget);
      expect(find.text('Survei'), findsOneWidget);
    });

    testWidgets('tap kartu menavigasi ke route', (tester) async {
      final repo = buildRepo();
      when(() => repo.getSession()).thenAnswer((_) async => null);
      final controller =
          await pumpScreen(tester, (c) => HomeScreen(controller: c), repo: repo);

      await tester.tap(find.text('LAPOR'));
      await tester.pump();
      expect(controller.currentRoute, AppRoute.report);
    });

    testWidgets('tour overlay tampil dan bisa next/prev/close', (tester) async {
      final repo = buildRepo();
      when(() => repo.getSession()).thenAnswer((_) async => null);
      final controller =
          await pumpScreen(tester, (c) => HomeScreen(controller: c), repo: repo);

      controller.startTour();
      await tester.pumpAndSettle();

      expect(find.text('Kenali Hak Anda'), findsWidgets);

      await tester.tap(find.byIcon(Icons.arrow_forward));
      await tester.pump();
      expect(controller.tourStep, 1);

      await tester.tap(find.byIcon(Icons.arrow_back));
      await tester.pump();
      expect(controller.tourStep, 0);

      await tester.tap(find.byIcon(Icons.close));
      await tester.pump();
      expect(controller.isTourOpen, isFalse);
    });

    testWidgets('tombol panduan membuka tour', (tester) async {
      final repo = buildRepo();
      when(() => repo.getSession()).thenAnswer((_) async => null);
      final controller =
          await pumpScreen(tester, (c) => HomeScreen(controller: c), repo: repo);

      await tester.tap(find.byTooltip('Panduan Aplikasi'));
      await tester.pump();
      expect(controller.isTourOpen, isTrue);
    });

    testWidgets('tombol notifikasi dan menu lainnya', (tester) async {
      final repo = buildRepo();
      when(() => repo.getSession()).thenAnswer((_) async => null);
      final controller =
          await pumpScreen(tester, (c) => HomeScreen(controller: c), repo: repo);

      await tester.tap(find.byTooltip('Notifikasi'));
      await tester.pump();
      expect(controller.currentRoute, AppRoute.notifications);

      controller.navigateTo(AppRoute.home);
      await tester.tap(find.byTooltip('Pengaturan'));
      await tester.pump();
      expect(controller.currentRoute, AppRoute.settings);
    });
  });

  group('CmsBannerCard', () {
    testWidgets('render judul dan jumlah like', (tester) async {
      var tapped = false;
      await tester.pumpWidget(
        MaterialApp(
          home: Scaffold(
            body: CmsBannerCard(
              title: 'Judul Banner',
              imageUrl: null,
              likes: 12,
              onTap: () => tapped = true,
            ),
          ),
        ),
      );
      expect(find.text('Judul Banner'), findsOneWidget);
      expect(find.text('12'), findsOneWidget);

      await tester.tap(find.byType(CmsBannerCard));
      expect(tapped, isTrue);
    });

    testWidgets('memakai asset lokal untuk file CMS yang dikenal', (tester) async {
      await tester.pumpWidget(
        MaterialApp(
          home: Scaffold(
            body: CmsBannerCard(
              title: 'Lokal',
              imageUrl: 'https://contoh.com/bkvybm1apqnhdfntlstk.jpg',
              likes: 1,
              onTap: () {},
            ),
          ),
        ),
      );
      final image = tester.widget<Image>(find.byType(Image));
      expect((image.image as AssetImage).assetName,
          'assets/images/cms/bkvybm1apqnhdfntlstk.jpg');
    });
  });

  test('helper fixtures tidak terpakai langsung', () {
    final FacilityItem f = sampleFacility();
    expect(f.name, 'Fasilitas');
  });
}

final _laportbcLogo = find.byWidgetPredicate(
  (w) =>
      w is Image &&
      w.image is AssetImage &&
      (w.image as AssetImage).assetName == 'assets/images/laportbc_logo.png',
);
