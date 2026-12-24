import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/core/data/lapor_repository.dart';
import 'package:lapor_tbc_flutter/features/rights/rights_screen.dart';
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
  });

  CmsNode buildTree() => sampleCmsNode(
        contentName: 'Root',
        childs: [
          sampleCmsNode(
            contentId: 1,
            contentName: 'Hak Pasien',
            childs: [
              sampleCmsNode(
                contentId: 2,
                contentName: 'Hak Mendapat Layanan',
                description: '<p>Detail hak</p>',
              ),
            ],
          ),
          sampleCmsNode(contentId: 3, contentName: 'Hak Anak', description: ''),
        ],
      );

  testWidgets('memuat daftar hak', (tester) async {
    when(() => repo.fetchRightsContent(languageId: any(named: 'languageId')))
        .thenAnswer((_) async => buildTree());

    await pumpScreen(tester, (c) => RightsScreen(controller: c), repo: repo);
    await tester.pumpAndSettle();

    expect(find.text('Hak Pasien'), findsOneWidget);
    expect(find.text('Hak Anak'), findsOneWidget);
  });

  testWidgets('tap grup membuka subgrup dan kembali', (tester) async {
    when(() => repo.fetchRightsContent(languageId: any(named: 'languageId')))
        .thenAnswer((_) async => buildTree());

    await pumpScreen(tester, (c) => RightsScreen(controller: c), repo: repo);
    await tester.pumpAndSettle();

    await tester.tap(find.text('Hak Pasien'));
    await tester.pumpAndSettle();
    expect(find.text('Hak Mendapat Layanan'), findsOneWidget);
    expect(find.text('Kembali ke Daftar Hak'), findsOneWidget);

    await tester.tap(find.text('Kembali ke Daftar Hak'));
    await tester.pumpAndSettle();
    expect(find.text('Hak Anak'), findsOneWidget);
  });

  testWidgets('tap artikel membuka bottom sheet', (tester) async {
    when(() => repo.fetchRightsContent(languageId: any(named: 'languageId')))
        .thenAnswer((_) async => buildTree());

    await pumpScreen(tester, (c) => RightsScreen(controller: c), repo: repo);
    await tester.pumpAndSettle();

    await tester.tap(find.text('Hak Anak'));
    await tester.pumpAndSettle();
    expect(find.text('Konten hak pasien TBC.'), findsWidgets);
    expect(find.text('Buka Dokumen Deklarasi Hak TB'), findsOneWidget);
  });

  testWidgets('query menyaring daftar', (tester) async {
    when(() => repo.fetchRightsContent(languageId: any(named: 'languageId')))
        .thenAnswer((_) async => buildTree());

    await pumpScreen(tester, (c) => RightsScreen(controller: c), repo: repo);
    await tester.pumpAndSettle();

    await tester.enterText(find.byType(TextField), 'anak');
    await tester.pump();
    expect(find.text('Hak Anak'), findsOneWidget);
    expect(find.text('Hak Pasien'), findsNothing);
  });
}
