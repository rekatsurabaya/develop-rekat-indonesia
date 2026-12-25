import 'package:flutter_test/flutter_test.dart';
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
              {
                'id': 'stok_obat',
                'title': 'Stok Obat Kurang',
                'question': 'Apakah faskes Anda mengalami kekosongan stok OAT bulan ini?',
              },
              {
                'id': 'umpan_balik',
                'title': 'Umpan Balik Kualitas Aplikasi',
                'question': 'Bagaimana pengalaman Anda menggunakan aplikasi Lapor TBC?',
              },
            ]);
    when(() => repo.submitSurveyResponse(
          surveyId: any(named: 'surveyId'),
          title: any(named: 'title'),
          answer: any(named: 'answer'),
          note: any(named: 'note'),
        )).thenAnswer((_) async {});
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

  testWidgets('mengisi survei menyimpan dan pindah ke ringkasan', (tester) async {
    await pumpSurvey(tester);

    await tester.tap(find.text('Stok Obat Kurang'));
    await tester.pumpAndSettle();

    expect(find.text('Kirim'), findsOneWidget);
    await tester.tap(find.text('Kirim'));
    await tester.pumpAndSettle();

    expect(find.text('Stok Obat Kurang'), findsWidgets);
    verify(() => repo.addNotification(
          title: any(named: 'title'),
          body: any(named: 'body'),
        )).called(1);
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
