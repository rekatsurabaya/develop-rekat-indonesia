import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/core/config/env_config.dart';
import 'package:lapor_tbc_flutter/core/network/api_client.dart';
import 'package:mocktail/mocktail.dart';

import 'helpers/fakes.dart';

void main() {
  late Dio dio;

  setUp(() {
    dio = MockDio();
    registerFallbackValues();
  });

  group('setAuthToken', () {
    test('menambah lalu menghapus header Authorization', () {
      final client = ApiClient(config: EnvConfig.staging, dio: dio);
      final options = BaseOptions();

      when(() => dio.options).thenReturn(options);

      client.setAuthToken('abc123');
      expect(client.authToken, 'abc123');
      expect(options.headers['Authorization'], 'Bearer abc123');

      client.setAuthToken(null);
      expect(client.authToken, isNull);
      expect(options.headers.containsKey('Authorization'), isFalse);
    });
  });

  group('post & get', () {
    test('post meneruskan path dan data ke dio', () async {
      final client = ApiClient(config: EnvConfig.staging, dio: dio);
      final response = Response<dynamic>(
        requestOptions: RequestOptions(path: 'x'),
        data: {'ok': true},
      );

      when(
        () => dio.post(any(), data: any(named: 'data')),
      ).thenAnswer((_) async => response);

      final res = await client.post('contoh/path', data: {'a': 1});
      expect(res.data, {'ok': true});
      verify(
        () => dio.post('contoh/path', data: {'a': 1}),
      ).called(1);
    });

    test('get mengirim queryParameters ke dio', () async {
      final client = ApiClient(config: EnvConfig.staging, dio: dio);
      final response = Response<dynamic>(
        requestOptions: RequestOptions(path: 'x'),
        data: [],
      );

      when(
        () => dio.get(any(), queryParameters: any(named: 'queryParameters')),
      ).thenAnswer((_) async => response);

      await client.get('daftar', queryParameters: {'page': 1});
      verify(
        () => dio.get('daftar', queryParameters: {'page': 1}),
      ).called(1);
    });
  });
}
