import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/core/state/app_controller.dart';
import 'package:mocktail/mocktail.dart';

import 'helpers/fakes.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  late MockLaporRepository repo;

  setUp(() {
    repo = MockLaporRepository();
    when(() => repo.getSession()).thenAnswer((_) async => null);
    when(() => repo.clearSession()).thenAnswer((_) async {});
  });

  AppController buildController() => AppController(repo: repo);

  group('navigasi', () {
    test('mulai dari home', () {
      expect(buildController().currentRoute, AppRoute.home);
    });

    test('navigateTo mendorong route dan mengabaikan duplikat berurutan', () {
      final c = buildController();
      c.navigateTo(AppRoute.report);
      expect(c.currentRoute, AppRoute.report);
      c.navigateTo(AppRoute.report);
      c.navigateTo(AppRoute.survey);
      c.goBack();
      expect(c.currentRoute, AppRoute.report);
    });

    test('navigateTo home mereset riwayat', () {
      final c = buildController();
      c.navigateTo(AppRoute.report);
      c.navigateTo(AppRoute.survey);
      c.navigateTo(AppRoute.home);
      expect(c.currentRoute, AppRoute.home);
      c.goBack();
      expect(c.currentRoute, AppRoute.home);
    });

    test('goBack pada home tetap home', () {
      final c = buildController();
      c.goBack();
      expect(c.currentRoute, AppRoute.home);
    });
  });

  group('tour', () {
    test('start, next, prev, close', () {
      final c = buildController();
      c.startTour();
      expect(c.isTourOpen, isTrue);
      expect(c.tourStep, 0);

      c.nextTourStep();
      expect(c.tourStep, 1);
      c.prevTourStep();
      expect(c.tourStep, 0);

      c.nextTourStep();
      c.prevTourStep();
      expect(c.tourStep, 0);

      c.closeTour();
      expect(c.isTourOpen, isFalse);
      expect(c.tourStep, 0);
    });

    test('nextTourStep melewati batas menutup tour', () {
      final c = buildController();
      c.startTour();
      for (var i = 0; i < 6; i++) {
        c.nextTourStep();
      }
      expect(c.isTourOpen, isFalse);
      expect(c.tourStep, 0);
    });
  });

  group('theme & bahasa', () {
    test('toggleTheme bolak-balik dan bisa dipaksa', () {
      final c = buildController();
      expect(c.isDarkMode, isFalse);
      c.toggleTheme();
      expect(c.isDarkMode, isTrue);
      c.toggleTheme(false);
      expect(c.isDarkMode, isFalse);
    });

    test('setLanguage mengubah id bahasa', () {
      final c = buildController();
      c.setLanguage(1);
      expect(c.languageId, 1);
    });

    test('tr memakai label, lalu fallback, dan key untuk English', () {
      final c = buildController();
      c.labels = {'Get Involved': 'LAPOR'};
      expect(c.tr('Get Involved', 'x'), 'LAPOR');
      expect(c.tr('Tidak Ada', 'fallback'), 'fallback');

      c.setLanguage(1);
      expect(c.tr('Get Involved', 'fallback'), 'Get Involved');
    });
  });

  group('sesi', () {
    test('bootstrap memuat session dan set ready', () async {
      when(() => repo.getSession())
          .thenAnswer((_) async => {'username': 'budi', 'role': 'user'});
      when(() => repo.retryPendingReports()).thenAnswer((_) async {});
      final c = buildController();
      await c.bootstrap();
      verify(() => repo.retryPendingReports()).called(1);
      expect(c.ready, isTrue);
      expect(c.session?['username'], 'budi');
    });

    test('logout membersihkan session', () async {
      when(() => repo.getSession())
          .thenAnswer((_) async => {'username': 'budi'});
      final c = buildController();
      await c.refreshSession();
      expect(c.session, isNotNull);
      await c.logout();
      expect(c.session, isNull);
      verify(() => repo.clearSession()).called(1);
    });
  });
}
