import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/core/state/app_controller.dart';
import 'package:lapor_tbc_flutter/features/notifications/notifications_screen.dart';
import 'package:mocktail/mocktail.dart';

import '../helpers/pump.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  testWidgets('menampilkan pesan kosong', (tester) async {
    final repo = buildRepo();
    when(() => repo.fetchNotifications()).thenAnswer((_) async => []);
    final controller = await pumpScreen(
      tester,
      (c) => NotificationsScreen(controller: c),
      repo: repo,
    );
    await tester.pumpAndSettle();
    expect(find.text('Tidak Ada Notifikasi Baru'), findsOneWidget);
    expect(find.text('notifikasi'), findsOneWidget);
    expect(controller.currentRoute, AppRoute.home);
  });
}
