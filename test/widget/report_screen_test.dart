import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/features/report/report_screen.dart';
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
    when(() => repo.fetchReports()).thenAnswer((_) async => []);
  });

  Future<void> pumpReport(WidgetTester tester) async {
    await pumpScreen(tester, (c) => ReportScreen(controller: c), repo: repo);
    await tester.pumpAndSettle();
  }

  testWidgets('menampilkan form laporan', (tester) async {
    await pumpReport(tester);
    expect(find.text('Laporan'), findsOneWidget);
    expect(find.text('Tanggapan'), findsOneWidget);
    expect(find.text('Apa yang ingin Anda laporkan?*'), findsOneWidget);
    expect(find.text('Kirim'), findsOneWidget);
  });

  testWidgets('tab tanggapan kosong menampilkan pesan', (tester) async {
    await pumpReport(tester);
    await tester.tap(find.text('Tanggapan'));
    await tester.pumpAndSettle();
    expect(
      find.textContaining('no challenges recorded'),
      findsOneWidget,
    );
  });

  testWidgets('kirim tanpa memilih opsi membuka dialog', (tester) async {
    await pumpReport(tester);
    await tester.tap(find.text('Kirim'));
    await tester.pumpAndSettle();
    expect(
      find.text('Please select an option for reporting an issue'),
      findsOneWidget,
    );
    await tester.tap(find.text('Baik'));
    await tester.pumpAndSettle();
  });

  testWidgets('search menyaring opsi dropdown', (tester) async {
    await pumpReport(tester);
    await tester.enterText(find.byType(TextField).first, 'stigma');
    await tester.pump();

    await tester.tap(find.text('Silakan pilih salah satu opsi'));
    await tester.pumpAndSettle();
    expect(find.text('Stigma dan Diskriminasi'), findsWidgets);
  });

  testWidgets('mengirim laporan dengan opsi terpilih', (tester) async {
    when(() => repo.submitReport(
          category: any(named: 'category'),
          facilityName: any(named: 'facilityName'),
          region: any(named: 'region'),
          description: any(named: 'description'),
          imagePath: any(named: 'imagePath'),
        )).thenAnswer((invocation) async => sampleReport(
          category: invocation.namedArguments[#category] as String,
        ));

    await pumpReport(tester);

    await tester.tap(find.text('Silakan pilih salah satu opsi'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Hambatan terhadap akses layanan').last);
    await tester.pumpAndSettle();

    await tester.tap(find.text('Kirim'));
    await tester.pumpAndSettle();

    verify(() => repo.submitReport(
          category: any(named: 'category'),
          facilityName: any(named: 'facilityName'),
          region: any(named: 'region'),
          description: any(named: 'description'),
          imagePath: any(named: 'imagePath'),
        )).called(1);
  });

  testWidgets('menampilkan riwayat laporan di tab tanggapan', (tester) async {
    when(() => repo.fetchReports()).thenAnswer(
      (_) async => [sampleReport(facilityName: 'Puskesmas Sehat')],
    );

    await pumpReport(tester);
    await tester.tap(find.text('Tanggapan'));
    await tester.pumpAndSettle();
    expect(find.textContaining('Puskesmas Sehat'), findsOneWidget);
  });

  testWidgets('tombol lihat per status membuka InboxScreen', (tester) async {
    when(() => repo.fetchReports()).thenAnswer(
      (_) async => [sampleReport(facilityName: 'Puskesmas Sehat')],
    );

    await pumpReport(tester);
    await tester.tap(find.text('Tanggapan'));
    await tester.pumpAndSettle();

    await tester.tap(find.text('Lihat per status'));
    await tester.pumpAndSettle();

    expect(find.text('Kotak Masuk Laporan'), findsOneWidget);
  });
}
