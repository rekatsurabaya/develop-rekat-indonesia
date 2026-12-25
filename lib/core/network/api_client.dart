import 'dart:convert';

import 'package:dio/dio.dart';
import '../config/env_config.dart';
import 'aes_util.dart';

class ApiClient {
  final EnvConfig config;
  final AesUtil _aesUtil;
  late final Dio _dio;
  String? _authToken;

  ApiClient({required this.config, Dio? dio, AesUtil? aesUtil})
      : _aesUtil = aesUtil ?? const AesUtil() {
    _dio = dio ??
        Dio(
          BaseOptions(
            baseUrl: config.baseUrl,
            connectTimeout: const Duration(seconds: 3),
            receiveTimeout: const Duration(seconds: 5),
            headers: {
              'Content-Type': 'application/json',
              'Accept': 'application/json',
            },
          ),
        );
  }

  void setAuthToken(String? token) {
    _authToken = token;
    if (token != null && token.isNotEmpty) {
      _dio.options.headers['Authorization'] = 'Bearer $token';
      _dio.options.headers['auth-token'] = token;
    } else {
      _dio.options.headers.remove('Authorization');
      _dio.options.headers.remove('auth-token');
    }
  }

  String? get authToken => _authToken;

  Future<Response<dynamic>> post(
    String path, {
    Map<String, dynamic>? data,
  }) async {
    final payload = data ?? <String, dynamic>{};
    if (!config.encryptRequests) {
      return _dio.post(path, data: payload);
    }
    if (config.aesPassphrase.isEmpty) {
      throw StateError(
        'AES_PASSPHRASE kosong: build production wajib memakai '
        '--dart-define=AES_PASSPHRASE=<secret>. Request tidak dikirim '
        'agar data tidak bocor sebagai plaintext.',
      );
    }

    final salt = _aesUtil.generateRandomHex();
    final iv = _aesUtil.generateRandomHex();
    final encrypted = _aesUtil.encrypt(
      salt,
      iv,
      config.aesPassphrase,
      jsonEncode(payload),
    );
    return _dio.post(
      path,
      data: <String, dynamic>{'_r': encrypted},
      options: Options(headers: {'_1': salt, '_2': iv}),
    );
  }

  Future<Response<dynamic>> get(
    String path, {
    Map<String, dynamic>? queryParameters,
  }) async {
    return _dio.get(path, queryParameters: queryParameters);
  }
}
