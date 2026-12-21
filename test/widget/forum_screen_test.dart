import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/features/forum/forum_screen.dart';
import 'package:material_ui/material_ui.dart';

import '../helpers/pump.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  testWidgets('menampilkan tab dan daftar forum', (tester) async {
    await pumpScreen(tester, (c) => ForumScreen(controller: c));

    expect(find.text('Forum'), findsOneWidget);
    expect(find.text('Teman sebaya'), findsOneWidget);
    expect(find.text('Pengguna'), findsOneWidget);
    expect(find.text('Kelompok Diskusi Hak Asasi Manusia'), findsOneWidget);
  });

  testWidgets('pindah tab ke pengguna', (tester) async {
    await pumpScreen(tester, (c) => ForumScreen(controller: c));

    await tester.tap(find.text('Pengguna'));
    await tester.pumpAndSettle();
    expect(find.text('Admin Lapor TBC'), findsOneWidget);
  });

  testWidgets('query menyaring forum', (tester) async {
    await pumpScreen(tester, (c) => ForumScreen(controller: c));

    await tester.enterText(find.byType(TextField), 'zzz');
    await tester.pump();
    expect(find.text('Kelompok Diskusi Hak Asasi Manusia'), findsNothing);
  });

  testWidgets('membuka ruang chat dan mengirim pesan', (tester) async {
    await pumpScreen(tester, (c) => ForumScreen(controller: c));

    await tester.tap(find.text('Kelompok Diskusi Hak Asasi Manusia'));
    await tester.pumpAndSettle();

    expect(find.text('WA Hotline'), findsOneWidget);

    final input = find.widgetWithText(TextField, 'Tulis pesan...');
    await tester.enterText(input, 'Halo semua');
    await tester.tap(find.byIcon(Icons.send));
    await tester.pump();

    expect(find.textContaining('Anda: Halo semua'), findsOneWidget);
  });
}
