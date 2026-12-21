import 'package:dio/dio.dart';
import 'package:lapor_tbc_flutter/core/data/lapor_repository.dart';
import 'package:mocktail/mocktail.dart';

class MockLaporRepository extends Mock implements LaporRepository {}

class MockDio extends Mock implements Dio {}

class FakeReportItem extends Fake implements ReportItem {}

void registerFallbackValues() {
  registerFallbackValue(<String, dynamic>{});
  registerFallbackValue('');
  registerFallbackValue(0);
}
