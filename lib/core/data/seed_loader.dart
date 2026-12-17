import 'dart:convert';
import 'package:flutter/services.dart';

class SeedLoader {
  static Map<String, String>? _translationsCache;

  static Future<Map<String, dynamic>> loadJsonMap(String assetPath) async {
    final raw = await rootBundle.loadString(assetPath);
    return jsonDecode(raw) as Map<String, dynamic>;
  }

  static Future<List<dynamic>> loadJsonList(String assetPath) async {
    final raw = await rootBundle.loadString(assetPath);
    return jsonDecode(raw) as List<dynamic>;
  }

  static Future<Map<String, String>> loadTranslations() async {
    if (_translationsCache != null) return _translationsCache!;
    final data = await loadJsonMap('assets/seed/translations_id.json');
    final labels = (data['data']?['label'] as Map<String, dynamic>?) ?? {};
    _translationsCache = labels.map((k, v) => MapEntry(k, v?.toString() ?? k));
    return _translationsCache!;
  }

  static String tr(Map<String, String> labels, String key, [String? fallback]) {
    return labels[key] ?? fallback ?? key;
  }
}
