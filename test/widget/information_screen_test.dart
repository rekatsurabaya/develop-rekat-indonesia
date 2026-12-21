import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/core/data/lapor_repository.dart';
import 'package:lapor_tbc_flutter/features/information/information_screen.dart';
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
            contentId: 10,
            contentName: 'Tab A',
            childs: [
              sampleCmsNode(
                contentId: 11,
                contentName: 'Artikel TB',
                description: '<p>Info TB</p>',
              ),
            ],
          ),
          sampleCmsNode(
            contentId: 20,
            contentName: 'Tab B',
            childs: [
              sampleCmsNode(contentId: 21, contentName: 'Sub B'),
            ],
          ),
        ],
      );

  testWidgets('memuat konten dan menampilkan tab', (tester) async {
    when(() => repo.fetchInfoContent(languageId: any(named: 'languageId')))
        .thenAnswer((_) async => buildTree());

    await pumpScreen(tester, (c) => InformationScreen(controller: c), repo: repo);
    await tester.pumpAndSettle();

    expect(find.text('Tab A'), findsOneWidget);
    expect(find.text('Artikel TB'), findsOneWidget);
  });

  testWidgets('query menyaring item', (tester) async {
    when(() => repo.fetchInfoContent(languageId: any(named: 'languageId')))
        .thenAnswer((_) async => buildTree());

    await pumpScreen(tester, (c) => InformationScreen(controller: c), repo: repo);
    await tester.pumpAndSettle();

    await tester.enterText(find.byType(TextField), 'tidak ada');
    await tester.pump();
    expect(find.text('Artikel TB'), findsNothing);
  });

  testWidgets('tap artikel membuka bottom sheet', (tester) async {
    when(() => repo.fetchInfoContent(languageId: any(named: 'languageId')))
        .thenAnswer((_) async => buildTree());

    await pumpScreen(tester, (c) => InformationScreen(controller: c), repo: repo);
    await tester.pumpAndSettle();

    await tester.tap(find.text('Artikel TB'));
    await tester.pumpAndSettle();
    expect(find.textContaining('Info TB'), findsWidgets);
  });

  testWidgets('konten null tetap render tanpa tab', (tester) async {
    when(() => repo.fetchInfoContent(languageId: any(named: 'languageId')))
        .thenAnswer((_) async => null);

    await pumpScreen(tester, (c) => InformationScreen(controller: c), repo: repo);
    await tester.pumpAndSettle();
    expect(find.text('Cari'), findsOneWidget);
  });
}
