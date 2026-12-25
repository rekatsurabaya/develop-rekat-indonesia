import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/core/data/lapor_repository.dart';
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
    when(() => repo.fetchServices()).thenAnswer((_) async => const [
          ServiceItem(id: 1, name: 'Hambatan terhadap akses layanan'),
          ServiceItem(id: 2, name: 'Stigma dan Diskriminasi'),
        ]);
    when(() => repo.fetchServiceQuestions(any())).thenAnswer((_) async => const [
          ServiceQuestion(
            id: 11,
            title: 'Detail',
            question: 'Ceritakan detail',
            type: 'text',
            options: {},
            isMandatory: true,
            sequenceId: 1,
          ),
        ]);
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

  testWidgets('mengirim laporan memakai layanan dan jawaban dari server', (tester) async {
    when(() => repo.submitReport(
          service: any(named: 'service'),
          questions: any(named: 'questions'),
          responses: any(named: 'responses'),
          imagePath: any(named: 'imagePath'),
        )).thenAnswer((_) async => sampleReport());

    await pumpReport(tester);

    await tester.tap(find.text('Silakan pilih salah satu opsi'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Hambatan terhadap akses layanan').last);
    await tester.pumpAndSettle();

    await tester.enterText(find.widgetWithText(TextField, 'Ceritakan detail *'), 'Obat habis');
    await tester.tap(find.text('Kirim'));
    await tester.pumpAndSettle();

    final captured = verify(() => repo.submitReport(
          service: captureAny(named: 'service'),
          questions: any(named: 'questions'),
          responses: captureAny(named: 'responses'),
          imagePath: any(named: 'imagePath'),
        )).captured;
    expect((captured[0] as ServiceItem).id, 1);
    expect(captured[1], {
      11: ['Obat habis'],
    });
  });

  testWidgets('pertanyaan wajib kosong menahan pengiriman', (tester) async {
    await pumpReport(tester);

    await tester.tap(find.text('Silakan pilih salah satu opsi'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Hambatan terhadap akses layanan').last);
    await tester.pumpAndSettle();

    await tester.tap(find.text('Kirim'));
    await tester.pumpAndSettle();

    expect(find.textContaining('Mohon isi'), findsOneWidget);
    verifyNever(() => repo.submitReport(
          service: any(named: 'service'),
          questions: any(named: 'questions'),
          responses: any(named: 'responses'),
          imagePath: any(named: 'imagePath'),
        ));
  });

  testWidgets('gagal memuat layanan menampilkan error dan coba lagi', (tester) async {
    when(() => repo.fetchServices()).thenThrow(StateError('offline'));
    await pumpReport(tester);

    expect(find.textContaining('Daftar layanan gagal dimuat'), findsOneWidget);
    expect(find.text('Coba lagi'), findsOneWidget);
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
    when(() => repo.fetchInbox()).thenAnswer(
      (_) async => InboxResult([sampleReport(facilityName: 'Puskesmas Sehat')], fromServer: true),
    );

    await pumpReport(tester);
    await tester.tap(find.text('Tanggapan'));
    await tester.pumpAndSettle();

    await tester.tap(find.text('Lihat per status'));
    await tester.pumpAndSettle();

    expect(find.text('Kotak Masuk Laporan'), findsOneWidget);
  });

  testWidgets('inbox memberi peringatan saat riwayat server tidak dapat dimuat', (tester) async {
    when(() => repo.fetchReports()).thenAnswer((_) async => []);
    when(() => repo.fetchInbox()).thenAnswer(
      (_) async => InboxResult(
        [sampleReport(facilityName: 'Lokal Saja').copyWith(syncStatus: SyncStatus.pendingSync)],
        fromServer: false,
      ),
    );

    await pumpReport(tester);
    await tester.tap(find.text('Tanggapan'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Lihat per status'));
    await tester.pumpAndSettle();

    expect(find.textContaining('Riwayat dari server tidak dapat dimuat'), findsOneWidget);
    expect(find.text('Belum terkirim'), findsOneWidget);
  });
}
