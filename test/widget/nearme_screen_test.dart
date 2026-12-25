import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/features/nearme/nearme_screen.dart';
import 'package:material_ui/material_ui.dart';
import 'package:mocktail/mocktail.dart';

import '../helpers/fixtures.dart';
import '../helpers/pump.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  late MockLaporRepository repo;

  setUp(() {
    repo = buildRepo();
    registerFallbackValues();
    when(() => repo.fetchRegions()).thenAnswer((_) async => ['Jakarta', 'Bandung']);
    when(() => repo.fetchFacilities(region: any(named: 'region'))).thenAnswer(
      (_) async => [
        sampleFacility(id: 1, name: 'Puskesmas A', region: 'Jakarta'),
        sampleFacility(
          id: 2,
          name: 'Klinik B',
          region: 'Bandung',
          latitude: '0',
          longitude: '0',
        ),
      ],
    );
  });

  Future<void> pumpNearme(WidgetTester tester) async {
    await pumpScreen(tester, (c) => NearmeScreen(controller: c), repo: repo);
    await tester.pump();
  }

  testWidgets('memuat daftar fasilitas', (tester) async {
    await pumpNearme(tester);
    expect(find.textContaining('Fasilitas Kesehatan TBC'), findsOneWidget);
  });

  testWidgets('membuka dialog filter dan memilih provinsi', (tester) async {
    await pumpNearme(tester);

    await tester.tap(find.text('Hospitals'));
    await tester.pumpAndSettle();
    expect(find.text('Filter Provinsi Faskes'), findsOneWidget);

    await tester.tap(find.text('Jakarta'));
    await tester.pumpAndSettle();

    verify(() => repo.fetchFacilities(region: 'Jakarta')).called(1);
  });

  testWidgets('search menyaring fasilitas', (tester) async {
    await pumpNearme(tester);

    await tester.enterText(find.byType(TextField), 'klinik');
    await tester.pump();
    expect(find.text('Klinik B'), findsWidgets);
  });

  testWidgets('tap fasilitas memilih marker', (tester) async {
    await pumpNearme(tester);

    await tester.drag(
      find.textContaining('Fasilitas Kesehatan TBC'),
      const Offset(0, -600),
    );
    await tester.pumpAndSettle();

    await tester.tap(find.text('Puskesmas A').first);
    await tester.pumpAndSettle();
    expect(find.byIcon(Icons.open_in_new), findsOneWidget);
  });
}
