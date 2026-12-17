import 'dart:convert';
import 'package:shared_preferences/shared_preferences.dart';
import '../network/api_client.dart';
import 'seed_loader.dart';

class FacilityItem {
  final int id;
  final String name;
  final String region;
  final String district;
  final String latitude;
  final String longitude;
  final String? typeIcon;

  FacilityItem({
    required this.id,
    required this.name,
    required this.region,
    required this.district,
    required this.latitude,
    required this.longitude,
    this.typeIcon,
  });

  factory FacilityItem.fromJson(Map<String, dynamic> json) {
    return FacilityItem(
      id: (json['id'] as num?)?.toInt() ?? 0,
      name: json['name']?.toString() ?? '-',
      region: json['region']?.toString() ?? json['state']?.toString() ?? '-',
      district: json['district']?.toString() ?? '-',
      latitude: json['latitude']?.toString() ?? '',
      longitude: json['longitude']?.toString() ?? '',
      typeIcon: json['type']?.toString(),
    );
  }
}

class CmsNode {
  final int contentId;
  final String contentName;
  final String descriptionHtml;
  final String? logoUrl;
  final int totalLikes;
  final List<CmsNode> childs;

  CmsNode({
    required this.contentId,
    required this.contentName,
    required this.descriptionHtml,
    this.logoUrl,
    this.totalLikes = 0,
    required this.childs,
  });

  factory CmsNode.fromJson(Map<String, dynamic> json) {
    final contentList = (json['contentList'] as List<dynamic>?) ?? [];
    final first = contentList.isNotEmpty
        ? contentList.first as Map<String, dynamic>
        : <String, dynamic>{};
    final rawChilds = (json['childs'] as List<dynamic>?) ?? [];
    return CmsNode(
      contentId: (json['contentId'] as num?)?.toInt() ?? 0,
      contentName: json['contentName']?.toString() ?? '',
      descriptionHtml: first['description']?.toString() ?? '',
      logoUrl: first['logoURL']?.toString(),
      totalLikes: (json['totalLikes'] as num?)?.toInt() ?? 0,
      childs: rawChilds
          .map((e) => CmsNode.fromJson(e as Map<String, dynamic>))
          .toList(),
    );
  }

  String get plainDescription {
    return descriptionHtml
        .replaceAll(RegExp(r'<br\s*/?>', caseSensitive: false), '\n')
        .replaceAll(RegExp(r'</p>', caseSensitive: false), '\n\n')
        .replaceAll(RegExp(r'<[^>]*>'), '')
        .replaceAll('&nbsp;', ' ')
        .replaceAll('&amp;', '&')
        .trim();
  }
}

class ReportItem {
  final String id;
  final String category;
  final String facilityName;
  final String region;
  final String description;
  final String status;
  final String createdAt;
  final String? imagePath;

  ReportItem({
    required this.id,
    required this.category,
    required this.facilityName,
    required this.region,
    required this.description,
    required this.status,
    required this.createdAt,
    this.imagePath,
  });

  Map<String, dynamic> toJson() => {
        'id': id,
        'category': category,
        'facilityName': facilityName,
        'region': region,
        'description': description,
        'status': status,
        'createdAt': createdAt,
        'imagePath': imagePath,
      };

  factory ReportItem.fromJson(Map<String, dynamic> json) => ReportItem(
        id: json['id']?.toString() ?? '',
        category: json['category']?.toString() ?? 'Hambatan Layanan',
        facilityName: json['facilityName']?.toString() ?? '-',
        region: json['region']?.toString() ?? '-',
        description: json['description']?.toString() ?? '',
        status: json['status']?.toString() ?? 'Open',
        createdAt: json['createdAt']?.toString() ?? '',
        imagePath: json['imagePath']?.toString(),
      );
}

class LaporRepository {
  final ApiClient api;
  static const String _reportsStorageKey = 'lapor_tbc_local_reports';
  static const String _userStorageKey = 'lapor_tbc_user_session';

  LaporRepository({required this.api});

  Future<List<String>> fetchRegions() async {
    if (!api.config.isStaging) {
      try {
        final res = await api.post(
          'nearme/getRegionListForNearmeByCommunityId',
          data: {'communityId': api.config.communityId},
        );
        if (res.data is Map && res.data['status'] == 200 && res.data['data'] is List) {
          return (res.data['data'] as List).map((e) => e.toString()).toList();
        }
      } catch (_) {}
    }
    final fallback = await SeedLoader.loadJsonMap('assets/seed/nearme_regions.json');
    return ((fallback['data'] as List<dynamic>?) ?? [])
        .map((e) => e.toString())
        .toList();
  }

  Future<List<FacilityItem>> fetchFacilities({String? region}) async {
    if (!api.config.isStaging) {
      try {
        final res = await api.post(
          'nearme/getNearmeByCommunityId',
          data: {
            'communityId': api.config.communityId,
            if (region != null && region.isNotEmpty) 'region': region,
          },
        );
        if (res.data is Map && res.data['status'] == 200 && res.data['data'] is List) {
          return (res.data['data'] as List)
              .map((e) => FacilityItem.fromJson(e as Map<String, dynamic>))
              .toList();
        }
      } catch (_) {}
    }

    final list = await SeedLoader.loadJsonList('assets/seed/seed_getNearmeByCommunityId.json');
    final all = list.map((e) => FacilityItem.fromJson(e as Map<String, dynamic>)).toList();
    if (region == null || region.isEmpty) return all;
    return all.where((f) => f.region.toLowerCase() == region.toLowerCase()).toList();
  }

  Future<CmsNode?> fetchRightsContent({int languageId = 43}) async {
    if (!api.config.isStaging) {
      try {
        final res = await api.post(
          'cms/getContentHierearchyTheme2',
          data: {
            'communityId': api.config.communityId,
            'contentId': 28,
            'languageId': languageId,
          },
        );
        if (res.data is Map && res.data['status'] == 200 && res.data['data'] is Map) {
          return CmsNode.fromJson(res.data['data'] as Map<String, dynamic>);
        }
      } catch (_) {}
    }

    if (languageId == 43) {
      try {
        final idSeed = await SeedLoader.loadJsonMap('assets/seed/live_cms28_id.json');
        final root = idSeed['data'];
        if (root is Map<String, dynamic>) {
          return CmsNode.fromJson(root);
        }
      } catch (_) {}
    }

    final seed = await SeedLoader.loadJsonMap('assets/seed/seed_cms28theme2.json');
    final root = seed['data']?['data'];
    if (root is Map<String, dynamic>) {
      return CmsNode.fromJson(root);
    }
    return null;
  }

  Future<CmsNode?> fetchInfoContent({int languageId = 43}) async {
    if (!api.config.isStaging) {
      try {
        final res = await api.post(
          'cms/getContentHierearchyTheme2',
          data: {
            'communityId': api.config.communityId,
            'contentId': 51,
            'languageId': languageId,
          },
        );
        if (res.data is Map && res.data['status'] == 200 && res.data['data'] is Map) {
          return CmsNode.fromJson(res.data['data'] as Map<String, dynamic>);
        }
      } catch (_) {}
    }

    if (languageId == 43) {
      try {
        final idSeed = await SeedLoader.loadJsonMap('assets/seed/live_cms51_id.json');
        final root = idSeed['data'];
        if (root is Map<String, dynamic>) {
          return CmsNode.fromJson(root);
        }
      } catch (_) {}
    }

    final seed = await SeedLoader.loadJsonMap('assets/seed/seed_cms51theme2.json');
    final root = seed['data']?['data'];
    if (root is Map<String, dynamic>) {
      return CmsNode.fromJson(root);
    }
    return null;
  }

  Future<List<ReportItem>> fetchReports() async {
    final prefs = await SharedPreferences.getInstance();
    final raw = prefs.getStringList(_reportsStorageKey) ?? [];
    return raw
        .map((s) => ReportItem.fromJson(jsonDecode(s) as Map<String, dynamic>))
        .toList()
        .reversed
        .toList();
  }

  Future<ReportItem> submitReport({
    required String category,
    required String facilityName,
    required String region,
    required String description,
    String? imagePath,
  }) async {
    final item = ReportItem(
      id: DateTime.now().millisecondsSinceEpoch.toString(),
      category: category,
      facilityName: facilityName,
      region: region,
      description: description,
      status: 'Open',
      createdAt: DateTime.now().toIso8601String().substring(0, 16).replaceFirst('T', ' '),
      imagePath: imagePath,
    );

    // Send to backend only when pointing to staging or explicitly enabled
    try {
      await api.post(
        'caseSetSurvey/addCaseSetForSurvey',
        data: {
          'communityId': api.config.communityId,
          'languageId': api.config.defaultLanguageId,
          'category': category,
          'facilityName': facilityName,
          'region': region,
          'description': description,
        },
      );
    } catch (_) {
      // Offline / staging fallback: saved locally below
    }

    final prefs = await SharedPreferences.getInstance();
    final existing = prefs.getStringList(_reportsStorageKey) ?? [];
    existing.add(jsonEncode(item.toJson()));
    await prefs.setStringList(_reportsStorageKey, existing);
    return item;
  }

  Future<Map<String, String>?> getSession() async {
    final prefs = await SharedPreferences.getInstance();
    final raw = prefs.getString(_userStorageKey);
    if (raw == null) return null;
    final map = jsonDecode(raw) as Map<String, dynamic>;
    return map.map((k, v) => MapEntry(k, v.toString()));
  }

  Future<void> saveSession({required String username, required String role}) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString(
      _userStorageKey,
      jsonEncode({'username': username, 'role': role}),
    );
  }

  Future<void> clearSession() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.remove(_userStorageKey);
  }
}
