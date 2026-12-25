import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/core/data/lapor_repository.dart';
import 'package:lapor_tbc_flutter/core/state/app_controller.dart';
import 'package:material_ui/material_ui.dart';
import 'package:mocktail/mocktail.dart';

import 'fakes.dart';

export 'fakes.dart';

MockLaporRepository buildRepo() {
  final repo = MockLaporRepository();
  // Komentar CMS dimuat otomatis di sheet artikel; default: belum ada komentar.
  registerFallbackValue(
    CmsNode(contentId: 0, contentName: '', descriptionHtml: '', childs: const []),
  );
  when(() => repo.fetchComments(any())).thenAnswer((_) async => const []);
  return repo;
}

Future<AppController> pumpScreen(
  WidgetTester tester,
  Widget Function(AppController controller) builder, {
  MockLaporRepository? repo,
  Size size = const Size(900, 1600),
}) async {
  tester.view.physicalSize = size;
  tester.view.devicePixelRatio = 1.0;
  addTearDown(tester.view.resetPhysicalSize);
  addTearDown(tester.view.resetDevicePixelRatio);

  final controller = AppController(repo: repo ?? buildRepo());
  await tester.pumpWidget(
    MaterialApp(
      theme: ThemeData(useMaterial3: true),
      home: ListenableBuilder(
        listenable: controller,
        builder: (context, _) => builder(controller),
      ),
    ),
  );
  await tester.pump();
  return controller;
}
