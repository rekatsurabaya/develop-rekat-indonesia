import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/core/state/app_controller.dart';
import 'package:lapor_tbc_flutter/features/notifications/notifications_screen.dart';

import '../helpers/pump.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  testWidgets('menampilkan pesan kosong', (tester) async {
    final controller = await pumpScreen(
      tester,
      (c) => NotificationsScreen(controller: c),
    );
    expect(find.text('Tidak Ada Notifikasi Baru'), findsOneWidget);
    expect(find.text('notifikasi'), findsOneWidget);
    expect(controller.currentRoute, AppRoute.home);
  });
}
