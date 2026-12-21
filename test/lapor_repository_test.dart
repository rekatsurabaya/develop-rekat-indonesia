import 'dart:convert';

import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/core/config/env_config.dart';
import 'package:lapor_tbc_flutter/core/data/lapor_repository.dart';
import 'package:lapor_tbc_flutter/core/network/api_client.dart';
import 'package:mocktail/mocktail.dart';
import 'package:shared_preferences/shared_preferences.dart';

import 'helpers/fakes.dart';
import 'helpers/fixtures.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  late MockDio dio;
  late LaporRepository repo;

  setUp(() {
    SharedPreferences.setMockInitialValues({});
    dio = MockDio();
    registerFallbackValues();
    repo = LaporRepository(
      api: ApiClient(config: EnvConfig.staging, dio: dio),
    );
  });

  group('laporan lokal', () {
    test('fetchReports kosong saat belum ada data', () async {
      expect(await repo.fetchReports(), isEmpty);
    });

    test('submitReport menyimpan lalu fetchReports mengembalikan terbaru dulu',
        () async {
      await repo.submitReport(
        category: 'Hambatan Layanan',
        facilityName: 'Puskesmas A',
        region: 'Jakarta',
        description: 'pertama',
      );
      await repo.submitReport(
        category: 'Hambatan Layanan',
        facilityName: 'Puskesmas B',
        region: 'Bandung',
        description: 'kedua',
      );

      final reports = await repo.fetchReports();
      expect(reports.length, 2);
      expect(reports.first.facilityName, 'Puskesmas B');
      expect(reports.first.status, 'Open');
    });

    test('submitReport tetap menyimpan walau backend gagal', () async {
      when(
        () => dio.post(any(), data: any(named: 'data')),
      ).thenThrow(DioException(requestOptions: RequestOptions(path: 'x')));

      final item = await repo.submitReport(
        category: 'Kategori',
        facilityName: 'Fasilitas',
        region: 'Wilayah',
        description: 'deskripsi',
      );
      expect(item.facilityName, 'Fasilitas');
      expect((await repo.fetchReports()).length, 1);
    });
  });

  group('sesi', () {
    test('getSession null saat kosong', () async {
      expect(await repo.getSession(), isNull);
    });

    test('saveSession lalu getSession dan clearSession', () async {
      await repo.saveSession(username: 'budi', role: 'user');
      final session = await repo.getSession();
      expect(session?['username'], 'budi');
      expect(session?['role'], 'user');

      await repo.clearSession();
      expect(await repo.getSession(), isNull);
    });
  });

  group('fetchFacilities (staging / seed)', () {
    test('mengembalikan semua fasilitas tanpa filter', () async {
      final all = await repo.fetchFacilities();
      expect(all.length, 553);
    });

    test('memfilter berdasarkan region (case-insensitive)', () async {
      final all = await repo.fetchFacilities();
      final region = all.first.region;

      final filtered = await repo.fetchFacilities(region: region.toUpperCase());
      expect(filtered, isNotEmpty);
      for (final f in filtered) {
        expect(f.region.toLowerCase(), region.toLowerCase());
      }
    });

    test('FacilityItem.fromJson memakai default saat field hilang', () {
      final item = FacilityItem.fromJson({});
      expect(item.id, 0);
      expect(item.name, '-');
      expect(item.region, '-');
    });
  });

  group('model', () {
    test('ReportItem round-trip toJson/fromJson', () {
      final original = sampleReport(imagePath: '/tmp/a.png');
      final restored = ReportItem.fromJson(jsonDecode(jsonEncode(original.toJson())));
      expect(restored.id, original.id);
      expect(restored.imagePath, '/tmp/a.png');
    });

    test('CmsNode.plainDescription membersihkan HTML', () {
      final node = CmsNode.fromJson({
        'contentId': 1,
        'contentName': 'Judul',
        'contentList': [
          {'description': '<p>Halo<br/>Dunia &amp; semua</p>'},
        ],
        'childs': [],
      });
      expect(node.plainDescription, contains('Halo'));
      expect(node.plainDescription, contains('Dunia & semua'));
      expect(node.plainDescription, isNot(contains('<p>')));
    });

    test('sampleFacility membangun model valid', () {
      final f = sampleFacility(region: 'Bogor');
      expect(f.region, 'Bogor');
    });
  });
}
