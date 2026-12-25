import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/core/data/lapor_repository.dart';
import 'package:lapor_tbc_flutter/features/survey/survey_screen.dart';
import 'package:material_ui/material_ui.dart';
import 'package:mocktail/mocktail.dart';
import 'package:shared_preferences/shared_preferences.dart';

import '../helpers/pump.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  late MockLaporRepository repo;

  setUp(() {
    SharedPreferences.setMockInitialValues({});
    repo = buildRepo();
    registerFallbackValues();
    when(() => repo.addNotification(
          title: any(named: 'title'),
          body: any(named: 'body'),
        )).thenAnswer((_) async {});
    when(() => repo.fetchSurveys(languageId: any(named: 'languageId')))
        .thenAnswer((_) async => const [
              SurveyItem(id: 1, name: 'Stok Obat Kurang'),
              SurveyItem(id: 2, name: 'Umpan Balik Kualitas Aplikasi'),
            ]);
    when(() => repo.fetchSurveySections(any(), languageId: any(named: 'languageId')))
        .thenAnswer((_) async => const [
              SurveySectionData(id: 10, name: 'Bagian 1', questions: [
                ServiceQuestion(
                  id: 100,
                  title: 'Stok',
                  question: 'Apakah stok OAT kosong?',
                  type: 'radio',
                  options: {'ya': 'Ya', 'tidak': 'Tidak'},
                  isMandatory: true,
                  sequenceId: 1,
                ),
              ]),
            ]);
    when(() => repo.submitSurvey(
          survey: any(named: 'survey'),
          sections: any(named: 'sections'),
          responses: any(named: 'responses'),
        )).thenAnswer((_) async => true);
  });

  Future<void> pumpSurvey(WidgetTester tester) async {
    await pumpScreen(tester, (c) => SurveyScreen(controller: c), repo: repo);
    await tester.pumpAndSettle();
  }

  testWidgets('menampilkan daftar survei', (tester) async {
    await pumpSurvey(tester);

    expect(find.text('Survei'), findsWidgets);
    expect(find.text('Stok Obat Kurang'), findsOneWidget);
    expect(find.text('Umpan Balik Kualitas Aplikasi'), findsOneWidget);
  });

  testWidgets('ringkasan kosong saat belum ada jawaban', (tester) async {
    await pumpSurvey(tester);

    await tester.tap(find.text('Ringkasan'));
    await tester.pumpAndSettle();
    expect(find.text('Belum ada ringkasan survei yang diisi.'), findsOneWidget);
  });

  testWidgets('pertanyaan wajib kosong menahan pengiriman survei', (tester) async {
    await pumpSurvey(tester);

    await tester.tap(find.text('Stok Obat Kurang'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Kirim'));
    await tester.pumpAndSettle();

    expect(find.textContaining('Mohon lengkapi'), findsOneWidget);
    verifyNever(() => repo.submitSurvey(
          survey: any(named: 'survey'),
          sections: any(named: 'sections'),
          responses: any(named: 'responses'),
        ));
  });

  testWidgets('mengisi survei mengirim jawaban per pertanyaan dan pindah ke ringkasan',
      (tester) async {
    await pumpSurvey(tester);

    await tester.tap(find.text('Stok Obat Kurang'));
    await tester.pumpAndSettle();
    await tester.tap(find.byType(DropdownButtonFormField<String>));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Ya').last);
    await tester.pumpAndSettle();
    await tester.tap(find.text('Kirim'));
    await tester.pumpAndSettle();

    final captured = verify(() => repo.submitSurvey(
          survey: captureAny(named: 'survey'),
          sections: any(named: 'sections'),
          responses: captureAny(named: 'responses'),
        )).captured;
    expect((captured[0] as SurveyItem).id, 1);
    expect(captured[1], {
      100: ['ya'],
    });
    verify(() => repo.addNotification(
          title: any(named: 'title'),
          body: any(named: 'body'),
        )).called(1);
  });

  testWidgets('gagal memuat daftar survei menampilkan error dan coba lagi', (tester) async {
    when(() => repo.fetchSurveys(languageId: any(named: 'languageId')))
        .thenThrow(StateError('offline'));
    await pumpSurvey(tester);

    expect(find.textContaining('Daftar survei gagal dimuat'), findsOneWidget);
    expect(find.text('Coba lagi'), findsOneWidget);
  });

  testWidgets('dialog survei bisa dibatalkan', (tester) async {
    await pumpSurvey(tester);

    await tester.tap(find.text('Stok Obat Kurang'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Batal'));
    await tester.pumpAndSettle();

    expect(find.byType(AlertDialog), findsNothing);
  });
}
