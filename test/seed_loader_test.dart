import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/core/data/seed_loader.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  group('SeedLoader', () {
    test('loadTranslations mengembalikan label Bahasa Indonesia', () async {
      final labels = await SeedLoader.loadTranslations();
      expect(labels['Get Involved'], 'LAPOR');
      expect(labels['Get Access'], 'Dapatkan Akses');
    });

    test('loadJsonList memuat 553 fasilitas', () async {
      final facilities = await SeedLoader.loadJsonList(
        'assets/seed/seed_getNearmeByCommunityId.json',
      );
      expect(facilities.length, 553);
    });

    test('loadJsonMap memuat CMS info', () async {
      final cms = await SeedLoader.loadJsonMap('assets/seed/live_cms51_id.json');
      expect(cms['status'], 200);
    });

    test('tr memakai fallback lalu key', () {
      final labels = {'A': 'Terjemahan'};
      expect(SeedLoader.tr(labels, 'A'), 'Terjemahan');
      expect(SeedLoader.tr(labels, 'B', 'fallback'), 'fallback');
      expect(SeedLoader.tr(labels, 'B'), 'B');
    });
  });
}
