import 'dart:convert';
import 'dart:math';
import 'package:dio/dio.dart' show DioException;
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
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

class CmsComment {
  final String userName;
  final String comment;
  final String? profileLink;

  const CmsComment({required this.userName, required this.comment, this.profileLink});

  factory CmsComment.fromJson(Map<String, dynamic> json) => CmsComment(
        userName: json['userName']?.toString() ?? 'Pengguna',
        comment: json['comment']?.toString() ?? '',
        profileLink: json['profileLink']?.toString(),
      );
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

/// Whether a report/survey submission actually reached the backend.
enum SyncStatus { synced, pendingSync }

class ReportItem {
  final String id;
  final String category;
  final String facilityName;
  final String region;
  final String description;
  final String status;
  final String createdAt;
  final String? imagePath;
  final SyncStatus syncStatus;
  final int? serviceId;
  final List<Map<String, dynamic>> answers;

  ReportItem({
    required this.id,
    required this.category,
    required this.facilityName,
    required this.region,
    required this.description,
    required this.status,
    required this.createdAt,
    this.imagePath,
    this.syncStatus = SyncStatus.synced,
    this.serviceId,
    this.answers = const [],
  });

  ReportItem copyWith({SyncStatus? syncStatus}) => ReportItem(
        id: id,
        category: category,
        facilityName: facilityName,
        region: region,
        description: description,
        status: status,
        createdAt: createdAt,
        imagePath: imagePath,
        syncStatus: syncStatus ?? this.syncStatus,
        serviceId: serviceId,
        answers: answers,
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'category': category,
        'facilityName': facilityName,
        'region': region,
        'description': description,
        'status': status,
        'createdAt': createdAt,
        'imagePath': imagePath,
        'syncStatus': syncStatus.name,
        'serviceId': serviceId,
        'answers': answers,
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
        syncStatus: json['syncStatus']?.toString() == 'pendingSync'
            ? SyncStatus.pendingSync
            : SyncStatus.synced,
        serviceId: (json['serviceId'] as num?)?.toInt(),
        answers: ((json['answers'] as List<dynamic>?) ?? [])
            .whereType<Map>()
            .map((e) => Map<String, dynamic>.from(e))
            .toList(),
      );
}

class SurveyItem {
  final int id;
  final String name;
  final String description;

  const SurveyItem({required this.id, required this.name, this.description = ''});

  factory SurveyItem.fromJson(Map<String, dynamic> json) => SurveyItem(
        id: (json['id'] as num?)?.toInt() ?? 0,
        name: json['name']?.toString() ?? 'Survei',
        description: json['description']?.toString() ?? '',
      );
}

class SurveySectionData {
  final int id;
  final String name;
  final List<ServiceQuestion> questions;

  const SurveySectionData({required this.id, required this.name, required this.questions});
}

class InboxResult {
  final List<ReportItem> items;
  final bool fromServer;
  const InboxResult(this.items, {required this.fromServer});
}

class ServiceItem {
  final int id;
  final String name;
  final String description;

  const ServiceItem({required this.id, required this.name, this.description = ''});

  factory ServiceItem.fromJson(Map<String, dynamic> json) => ServiceItem(
        id: (json['id'] as num?)?.toInt() ?? 0,
        name: json['name']?.toString() ?? '-',
        description: json['description']?.toString() ?? '',
      );
}

class ServiceQuestion {
  final int id;
  final String title;
  final String question;
  final String type;
  final Map<String, String> options;
  final bool isMandatory;
  final int sequenceId;

  const ServiceQuestion({
    required this.id,
    required this.title,
    required this.question,
    required this.type,
    required this.options,
    required this.isMandatory,
    required this.sequenceId,
  });

  bool get hasOptions => options.isNotEmpty;

  factory ServiceQuestion.fromJson(Map<String, dynamic> json) {
    final rawOptions = json['optionMap'];
    return ServiceQuestion(
      id: (json['id'] as num?)?.toInt() ?? 0,
      title: json['title']?.toString() ?? '',
      question: json['question']?.toString() ?? '',
      type: json['type']?.toString() ?? 'text',
      options: rawOptions is Map
          ? rawOptions.map((k, v) => MapEntry(k.toString(), v.toString()))
          : <String, String>{},
      isMandatory: json['isMandatory'] == true,
      sequenceId: (json['sequenceId'] as num?)?.toInt() ?? 0,
    );
  }

  /// Shape expected by `caseSetSurvey/addCaseSetForSurvey` (QuestionResponse).
  Map<String, dynamic> toSurveyAnswer(List<String> values) => {
        'id': id,
        'surveySectionQuestionId': id,
        'title': title,
        'question': question,
        'type': type,
        'optionMap': options,
        'isMandatory': isMandatory,
        'response': {'value': values},
      };

  /// Shape expected by `caseSetForService/addCaseForService` (QuestionResponse).
  Map<String, dynamic> toAnswer(List<String> values) => {
        'id': id,
        'serviceQuestionId': id,
        'title': title,
        'question': question,
        'type': type,
        'optionMap': options,
        'isMandatory': isMandatory,
        'response': {'value': values},
      };
}

class NotificationItem {
  final String id;
  final String title;
  final String body;
  final String createdAt;
  final bool read;

  NotificationItem({
    required this.id,
    required this.title,
    required this.body,
    required this.createdAt,
    this.read = false,
  });

  NotificationItem copyWith({bool? read}) => NotificationItem(
        id: id,
        title: title,
        body: body,
        createdAt: createdAt,
        read: read ?? this.read,
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'title': title,
        'body': body,
        'createdAt': createdAt,
        'read': read,
      };

  factory NotificationItem.fromJson(Map<String, dynamic> json) => NotificationItem(
        id: json['id']?.toString() ?? '',
        title: json['title']?.toString() ?? '',
        body: json['body']?.toString() ?? '',
        createdAt: json['createdAt']?.toString() ?? '',
        read: json['read'] == true,
      );
}

class LaporRepository {
  final ApiClient api;
  static const String _reportsStorageKey = 'lapor_tbc_local_reports';
  static const String _userStorageKey = 'lapor_tbc_user_session';
  static const String _notificationsStorageKey = 'lapor_tbc_local_notifications';
  static const String _tokenStorageKey = 'lapor_tbc_auth_token';
  static const FlutterSecureStorage _secureStorage = FlutterSecureStorage();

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

  static const List<ServiceItem> _fallbackServices = [
    ServiceItem(id: -1, name: 'Hambatan terhadap akses layanan'),
    ServiceItem(id: -2, name: 'Keluhan terhadap Enabler'),
    ServiceItem(id: -3, name: 'Stigma dan Diskriminasi'),
    ServiceItem(id: -4, name: 'Layanan Kesehatan Mental'),
  ];

  static const List<ServiceQuestion> _fallbackQuestions = [
    ServiceQuestion(
      id: -1,
      title: 'Lokasi / Nama Faskes',
      question: 'Lokasi / Nama Faskes',
      type: 'text',
      options: {},
      isMandatory: false,
      sequenceId: 1,
    ),
    ServiceQuestion(
      id: -2,
      title: 'Detail',
      question: 'Ceritakan detail kendala / hambatan',
      type: 'text',
      options: {},
      isMandatory: false,
      sequenceId: 2,
    ),
  ];

  /// Daftar layanan pelaporan dari server. Di production kegagalan dilempar
  /// (bukan diganti data palsu) supaya UI bisa menampilkan error + coba lagi.
  Future<List<ServiceItem>> fetchServices({int? languageId}) async {
    if (api.config.isStaging) return _fallbackServices;
    final res = await api.post(
      'getInvolved/getServiceByCommunityId',
      data: {
        'communityId': api.config.communityId,
        'languageId': languageId ?? api.config.defaultLanguageId,
      },
    );
    if (res.data is! Map || res.data['status'] != 200 || res.data['data'] is! List) {
      throw StateError('Respons daftar layanan tidak valid');
    }
    return (res.data['data'] as List)
        .whereType<Map>()
        .map((e) => Map<String, dynamic>.from(e))
        .where((e) => e['isActive'] != false && e['visibleOnApp'] != false)
        .map(ServiceItem.fromJson)
        .where((e) => e.id != 0)
        .toList();
  }

  Future<List<ServiceQuestion>> fetchServiceQuestions(int serviceId, {int? languageId}) async {
    if (api.config.isStaging) return _fallbackQuestions;
    final res = await api.post(
      'getInvolved/getQuestionsByServiceId',
      data: {
        'communityId': api.config.communityId,
        'serviceId': serviceId,
        'languageId': languageId ?? api.config.defaultLanguageId,
      },
    );
    if (res.data is! Map || res.data['status'] != 200 || res.data['data'] is! List) {
      throw StateError('Respons pertanyaan layanan tidak valid');
    }
    final questions = <ServiceQuestion>[];
    for (final section in (res.data['data'] as List).whereType<Map>()) {
      final list = section['questionnaire'];
      if (list is! List) continue;
      for (final q in list.whereType<Map>()) {
        final map = Map<String, dynamic>.from(q);
        if (map['isActive'] == false || map['isVisibleforApp'] == false) continue;
        questions.add(ServiceQuestion.fromJson(map));
      }
    }
    questions.sort((a, b) => a.sequenceId.compareTo(b.sequenceId));
    return questions;
  }

  Future<ReportItem> submitReport({
    required ServiceItem service,
    required List<ServiceQuestion> questions,
    required Map<int, List<String>> responses,
    String? imagePath,
  }) async {
    final answers = questions
        .map((q) => q.toAnswer(responses[q.id] ?? const ['']))
        .toList();
    final summary = responses.values
        .expand((v) => v)
        .where((v) => v.trim().isNotEmpty)
        .join(' • ');

    final item = ReportItem(
      id: DateTime.now().millisecondsSinceEpoch.toString(),
      category: service.name,
      facilityName: '-',
      region: '-',
      description: summary,
      status: 'Open',
      createdAt: DateTime.now().toIso8601String().substring(0, 16).replaceFirst('T', ' '),
      imagePath: imagePath,
      serviceId: service.id,
      answers: answers,
    );

    final sent = await _sendReportToBackend(item);
    final saved = sent ? item.copyWith(syncStatus: SyncStatus.synced) : item.copyWith(syncStatus: SyncStatus.pendingSync);

    final prefs = await SharedPreferences.getInstance();
    final existing = prefs.getStringList(_reportsStorageKey) ?? [];
    existing.add(jsonEncode(saved.toJson()));
    await prefs.setStringList(_reportsStorageKey, existing);

    await addNotification(
      title: sent ? 'Laporan terkirim' : 'Laporan tersimpan, belum terkirim',
      body: sent
          ? 'Laporan "${service.name}" telah tercatat di server.'
          : 'Laporan "${service.name}" tersimpan di perangkat dan akan dikirim ulang saat koneksi tersedia dan Anda sudah masuk.',
    );

    return saved;
  }

  Future<bool> _sendReportToBackend(ReportItem item) async {
    final serviceId = item.serviceId;
    if (serviceId == null) return false;
    final session = await getSession();
    final userId = int.tryParse(session?['userId'] ?? '');
    if (userId == null) return false;
    try {
      final res = await api.post(
        'caseSetForService/addCaseForService',
        data: {
          'communityId': api.config.communityId,
          'languageId': api.config.defaultLanguageId,
          'userId': userId,
          'serviceId': serviceId,
          'serviceName': item.category,
          'caseStatus': {'id': '1', 'status': 'Open'},
          'communicationDetails': {'channel': 'WebApp'},
          'questionResponse': item.answers,
          'offlineDate': '${item.createdAt}:00',
        },
      );
      return res.data is Map && res.data['status'] == 200;
    } catch (_) {
      return false;
    }
  }

  /// Retries every locally-stored report still marked [SyncStatus.pendingSync].
  /// Call this on app start/resume or when connectivity is restored so a
  /// failed submission does not stay silently stuck on the device forever.
  Future<void> retryPendingReports() async {
    await _retryPendingSurveys();
    final prefs = await SharedPreferences.getInstance();
    final raw = prefs.getStringList(_reportsStorageKey) ?? [];
    final items = raw.map((s) => ReportItem.fromJson(jsonDecode(s) as Map<String, dynamic>)).toList();

    var changed = false;
    for (var i = 0; i < items.length; i++) {
      final item = items[i];
      if (item.syncStatus != SyncStatus.pendingSync) continue;
      if (await _sendReportToBackend(item)) {
        items[i] = item.copyWith(syncStatus: SyncStatus.synced);
        changed = true;
      }
    }

    if (changed) {
      await prefs.setStringList(
        _reportsStorageKey,
        items.map((e) => jsonEncode(e.toJson())).toList(),
      );
    }
  }

  static const List<String> inboxStatuses = ['Open', 'Validated', 'Resolved', 'Declined'];

  /// Riwayat laporan dari server (digabung dengan laporan lokal yang belum
  /// terkirim). [InboxResult.fromServer] false berarti hanya data lokal.
  Future<InboxResult> fetchInbox() async {
    final local = await fetchReports();
    if (api.config.isStaging) return InboxResult(local, fromServer: false);

    final session = await getSession();
    final userId = int.tryParse(session?['userId'] ?? '');
    if (userId == null) return InboxResult(local, fromServer: false);

    final remote = <ReportItem>[];
    try {
      for (final status in inboxStatuses) {
        final res = await api.post(
          'caseSetForService/getCaseListForInboxWithGlobalFilters',
          data: {
            'communityId': api.config.communityId,
            'selectedLanguage': api.config.defaultLanguageId,
            'userId': userId,
            'communityService': false,
            'loadAllData': false,
            'caseStatus': status,
            'limitDataFlag': true,
            'limitFrom': 0,
            'limitTo': 50,
            'caseStatusList': [status],
            'isDefaultFilters': true,
            'dashboardV2': true,
          },
        );
        if (res.data is! Map || res.data['status'] != 200) {
          return InboxResult(local, fromServer: false);
        }
        final serviceCaseList = (res.data['data'] as Map?)?['serviceCaseList'];
        if (serviceCaseList is! Map) continue;
        for (final byStatus in serviceCaseList.values.whereType<Map>()) {
          final cases = byStatus[status];
          if (cases is! List) continue;
          for (final c in cases.whereType<Map>()) {
            remote.add(ReportItem(
              id: c['caseId']?.toString() ?? '',
              category: c['serviceName']?.toString() ?? '-',
              facilityName: (c['nearmeCaseIdDetails'] is Map
                      ? (c['nearmeCaseIdDetails'] as Map)['name']?.toString()
                      : null) ??
                  '-',
              region: '-',
              description: '',
              status: status,
              createdAt: _formatServerDate(c['createdDate']),
            ));
          }
        }
      }
    } catch (_) {
      return InboxResult(local, fromServer: false);
    }

    remote.sort((a, b) => b.createdAt.compareTo(a.createdAt));
    final pending = local.where((r) => r.syncStatus == SyncStatus.pendingSync);
    return InboxResult([...pending, ...remote], fromServer: true);
  }

  static String _formatServerDate(Object? value) {
    DateTime? d;
    if (value is num) {
      d = DateTime.fromMillisecondsSinceEpoch(value.toInt());
    } else if (value is String) {
      d = DateTime.tryParse(value);
      if (d == null) return value;
    }
    if (d == null) return '';
    return d.toIso8601String().substring(0, 16).replaceFirst('T', ' ');
  }

  Future<List<NotificationItem>> fetchNotifications() async {
    final prefs = await SharedPreferences.getInstance();
    final raw = prefs.getStringList(_notificationsStorageKey) ?? [];
    return raw
        .map((s) => NotificationItem.fromJson(jsonDecode(s) as Map<String, dynamic>))
        .toList()
        .reversed
        .toList();
  }

  Future<void> addNotification({required String title, required String body}) async {
    final item = NotificationItem(
      id: DateTime.now().millisecondsSinceEpoch.toString(),
      title: title,
      body: body,
      createdAt: DateTime.now().toIso8601String().substring(0, 16).replaceFirst('T', ' '),
    );
    final prefs = await SharedPreferences.getInstance();
    final existing = prefs.getStringList(_notificationsStorageKey) ?? [];
    existing.add(jsonEncode(item.toJson()));
    await prefs.setStringList(_notificationsStorageKey, existing);
  }

  Future<void> markNotificationRead(String id) async {
    final prefs = await SharedPreferences.getInstance();
    final existing = prefs.getStringList(_notificationsStorageKey) ?? [];
    final updated = existing.map((s) {
      final item = NotificationItem.fromJson(jsonDecode(s) as Map<String, dynamic>);
      if (item.id != id) return s;
      return jsonEncode(item.copyWith(read: true).toJson());
    }).toList();
    await prefs.setStringList(_notificationsStorageKey, updated);
  }

  static const List<SurveyItem> _fallbackSurveys = [
    SurveyItem(id: -1, name: 'Stok Obat Kurang'),
    SurveyItem(id: -2, name: 'Umpan Balik Kualitas Aplikasi'),
  ];

  static const List<ServiceQuestion> _fallbackSurveyQuestions = [
    ServiceQuestion(
      id: -1,
      title: 'Jawaban',
      question: 'Bagaimana pengalaman Anda?',
      type: 'text',
      options: {},
      isMandatory: false,
      sequenceId: 1,
    ),
  ];

  /// Di production kegagalan dilempar supaya UI menampilkan error + coba lagi,
  /// bukan mengganti dengan survei palsu.
  Future<List<SurveyItem>> fetchSurveys({int? languageId}) async {
    if (api.config.isStaging) return _fallbackSurveys;
    final res = await api.post(
      'survey/getSurveyByCommunityId',
      data: {
        'communityId': api.config.communityId,
        'languageId': languageId ?? api.config.defaultLanguageId,
      },
    );
    if (res.data is! Map || res.data['status'] != 200 || res.data['data'] is! List) {
      throw StateError('Respons daftar survei tidak valid');
    }
    return (res.data['data'] as List)
        .whereType<Map>()
        .map((e) => Map<String, dynamic>.from(e))
        .where((e) => e['isActive'] != false && e['isVisibleforApp'] != false)
        .map(SurveyItem.fromJson)
        .where((e) => e.id != 0)
        .toList();
  }

  Future<List<SurveySectionData>> fetchSurveySections(int surveyId, {int? languageId}) async {
    if (api.config.isStaging) {
      return const [
        SurveySectionData(id: -1, name: '', questions: _fallbackSurveyQuestions),
      ];
    }
    final lang = languageId ?? api.config.defaultLanguageId;
    final sectionsRes = await api.post(
      'survey/getSectionBySurveyId',
      data: {'communityId': api.config.communityId, 'surveyId': surveyId, 'languageId': lang},
    );
    if (sectionsRes.data is! Map ||
        sectionsRes.data['status'] != 200 ||
        sectionsRes.data['data'] is! List) {
      throw StateError('Respons bagian survei tidak valid');
    }
    final sections = <SurveySectionData>[];
    for (final raw in (sectionsRes.data['data'] as List).whereType<Map>()) {
      final section = Map<String, dynamic>.from(raw);
      if (section['isActive'] == false) continue;
      final sectionId = (section['id'] as num?)?.toInt();
      if (sectionId == null) continue;
      final qRes = await api.post(
        'survey/getSurveySectionQuestionsBySectionId',
        data: {
          'communityId': api.config.communityId,
          'surveyId': surveyId,
          'sectionId': sectionId,
          'languageId': lang,
        },
      );
      if (qRes.data is! Map || qRes.data['status'] != 200) {
        throw StateError('Respons pertanyaan survei tidak valid');
      }
      final data = qRes.data['data'];
      final blocks = data is List ? data : [data];
      final questions = <ServiceQuestion>[];
      for (final block in blocks.whereType<Map>()) {
        final list = block['questionnaire'];
        if (list is! List) continue;
        for (final q in list.whereType<Map>()) {
          final map = Map<String, dynamic>.from(q);
          if (map['isActive'] == false) continue;
          questions.add(ServiceQuestion.fromJson(map));
        }
      }
      questions.sort((a, b) => a.sequenceId.compareTo(b.sequenceId));
      sections.add(SurveySectionData(
        id: sectionId,
        name: section['name']?.toString() ?? '',
        questions: questions,
      ));
    }
    return sections;
  }

  static const String _pendingSurveysKey = 'lapor_tbc_pending_surveys';

  /// true bila server mengonfirmasi. Bila gagal (atau belum login), jawaban
  /// disimpan di antrean dan dikirim ulang oleh [retryPendingReports].
  Future<bool> submitSurvey({
    required SurveyItem survey,
    required List<SurveySectionData> sections,
    required Map<int, List<String>> responses,
  }) async {
    final answers = [
      for (final section in sections)
        [for (final q in section.questions) q.toSurveyAnswer(responses[q.id] ?? const [''])],
    ];
    final entry = <String, dynamic>{
      'surveyId': survey.id,
      'surveyName': survey.name,
      'sectionIds': sections.map((e) => e.id).toList(),
      'answers': answers,
      'offlineDate': DateTime.now().toIso8601String().substring(0, 19).replaceFirst('T', ' '),
    };
    final sent = await _sendSurvey(entry);
    if (!sent) {
      final prefs = await SharedPreferences.getInstance();
      final pending = prefs.getStringList(_pendingSurveysKey) ?? [];
      pending.add(jsonEncode(entry));
      await prefs.setStringList(_pendingSurveysKey, pending);
    }
    return sent;
  }

  Future<bool> _sendSurvey(Map<String, dynamic> entry) async {
    final session = await getSession();
    final userId = int.tryParse(session?['userId'] ?? '');
    if (userId == null) return false;
    final sectionIds = (entry['sectionIds'] as List).map((e) => (e as num).toInt()).toList();
    final answers = entry['answers'] as List;
    final multiple = sectionIds.length > 1;
    try {
      final res = await api.post(
        multiple
            ? 'caseSetSurvey/addCaseSetForSurveyWithMultipleSections'
            : 'caseSetSurvey/addCaseSetForSurvey',
        data: {
          'communityId': api.config.communityId,
          'languageId': api.config.defaultLanguageId,
          'userId': userId,
          'surveyId': entry['surveyId'],
          'sectionId': multiple ? sectionIds : sectionIds.first,
          'questionResponse': multiple ? answers : answers.first,
          'communicationDetails': {'channel': 'WebApp'},
          'offlineDate': entry['offlineDate'],
        },
      );
      return res.data is Map && res.data['status'] == 200;
    } catch (_) {
      return false;
    }
  }

  Future<void> _retryPendingSurveys() async {
    final prefs = await SharedPreferences.getInstance();
    final pending = prefs.getStringList(_pendingSurveysKey) ?? [];
    if (pending.isEmpty) return;
    final remaining = <String>[];
    for (final raw in pending) {
      final entry = Map<String, dynamic>.from(jsonDecode(raw) as Map);
      if (!await _sendSurvey(entry)) remaining.add(raw);
    }
    if (remaining.length != pending.length) {
      await prefs.setStringList(_pendingSurveysKey, remaining);
    }
  }

  Future<int> pendingSurveyCount() async {
    final prefs = await SharedPreferences.getInstance();
    return (prefs.getStringList(_pendingSurveysKey) ?? []).length;
  }

  static const String _deviceIdKey = 'lapor_tbc_device_uuid';

  Future<String> _deviceId() async {
    final prefs = await SharedPreferences.getInstance();
    var id = prefs.getString(_deviceIdKey);
    if (id == null || id.isEmpty) {
      final r = Random.secure();
      id = List.generate(16, (_) => r.nextInt(256).toRadixString(16).padLeft(2, '0')).join();
      await prefs.setString(_deviceIdKey, id);
    }
    return id;
  }

  Map<String, dynamic>? _dataMap(Object? body) {
    if (body is Map && body['status'] == 200 && body['data'] is Map) {
      return Map<String, dynamic>.from(body['data'] as Map);
    }
    return null;
  }

  /// Mendaftar anonim berbasis ID perangkat, sama seperti aplikasi lama
  /// (`user/addApplicant`). Backend tidak menyimpan password untuk jalur ini.
  /// Mengembalikan null bila berhasil, atau pesan error untuk ditampilkan.
  Future<String?> registerApplicant({required String nickName}) async {
    if (api.config.isStaging) {
      await saveSession(username: nickName, role: 'Pengguna');
      return null;
    }
    final serial = await _deviceId();
    Map<String, dynamic>? data;
    try {
      final res = await api.post(
        'user/addApplicant',
        data: {
          'communityId': api.config.communityId,
          'userName': nickName,
          'preferredLanguageId': api.config.defaultLanguageId,
          'geoLocation': false,
          'communicationDetails': {'channel': 'WebApp'},
          'deviceDetails': {'serialNumber': serial},
          'profile': {'nickName': nickName},
        },
      );
      data = _dataMap(res.data);
    } on DioException catch (e) {
      if (e.response?.statusCode == 400) {
        return _recoverExistingApplicant(serial, nickName);
      }
      return 'Pendaftaran gagal. Periksa koneksi internet lalu coba lagi.';
    } catch (_) {
      return 'Pendaftaran gagal. Periksa koneksi internet lalu coba lagi.';
    }
    if (data == null || data['userId'] == null) {
      return 'Server tidak mengembalikan data pendaftaran yang valid.';
    }
    await _saveApplicantSession(data, nickName);
    return null;
  }

  Future<String?> _recoverExistingApplicant(String serial, String nickName) async {
    try {
      final res = await api.post(
        'user/checkIfApplicantExists',
        data: {'communityId': api.config.communityId, 'serialNumber': serial},
      );
      final data = _dataMap(res.data);
      if (data == null || data['userId'] == null) {
        return 'Perangkat ini sudah terdaftar, tetapi data akun tidak ditemukan.';
      }
      await _saveApplicantSession(data, nickName);
      return null;
    } catch (_) {
      return 'Perangkat ini sudah terdaftar, tetapi akun gagal dipulihkan. Coba lagi.';
    }
  }

  Future<void> _saveApplicantSession(Map<String, dynamic> data, String nickName) {
    return saveSession(
      username: data['userName']?.toString() ?? nickName,
      role: data['roleType']?.toString() ?? data['roleName']?.toString() ?? 'Pengguna',
      userId: data['userId']?.toString(),
    );
  }

  /// Suka / batal suka konten CMS (`cms/likeContent` / `cms/unlikeContent`).
  /// Null = berhasil, selain itu pesan error.
  Future<String?> setContentLike({required CmsNode node, required bool like}) async {
    final session = await getSession();
    final userId = int.tryParse(session?['userId'] ?? '');
    if (userId == null) {
      return 'Masuk atau daftar terlebih dahulu agar bisa menyukai konten.';
    }
    if (api.config.isStaging) return null;
    try {
      final res = await api.post(
        like ? 'cms/likeContent' : 'cms/unlikeContent',
        data: {
          'communityId': api.config.communityId,
          'contentId': node.contentId,
          'contentName': node.contentName,
          'userId': userId,
          'userName': session?['username'],
          'languageId': api.config.defaultLanguageId,
          'isLiked': like,
        },
      );
      if (res.data is Map && res.data['status'] == 200) return null;
      return 'Server menolak permintaan.';
    } catch (_) {
      return 'Gagal terhubung ke server. Coba lagi.';
    }
  }

  /// Komentar sebuah konten CMS (`cms/getContentWiseComments`).
  /// Mengembalikan daftar kosong bila staging atau gagal.
  Future<List<CmsComment>> fetchComments(CmsNode node) async {
    if (api.config.isStaging) return const [];
    try {
      final res = await api.post(
        'cms/getContentWiseComments',
        data: {
          'contentId': node.contentId,
          'communityId': api.config.communityId,
          'languageId': api.config.defaultLanguageId,
        },
      );
      final body = res.data;
      final raw = body is Map ? body['data'] : null;
      if (raw is! List) return const [];
      return raw
          .whereType<Map>()
          .map((e) => CmsComment.fromJson(Map<String, dynamic>.from(e)))
          .where((c) => c.comment.trim().isNotEmpty)
          .toList();
    } catch (_) {
      return const [];
    }
  }

  /// Kirim komentar (`cms/addCommentToContent`). Null = berhasil,
  /// selain itu pesan error untuk pengguna.
  Future<String?> addComment({required CmsNode node, required String comment}) async {
    final text = comment.trim();
    if (text.isEmpty) return 'Komentar tidak boleh kosong.';
    final session = await getSession();
    final userId = int.tryParse(session?['userId'] ?? '');
    if (userId == null) {
      return 'Masuk atau daftar terlebih dahulu agar bisa berkomentar.';
    }
    if (api.config.isStaging) return null;
    try {
      final res = await api.post(
        'cms/addCommentToContent',
        data: {
          'communityId': api.config.communityId,
          'contentId': node.contentId,
          'contentName': node.contentName,
          'comment': text,
          'userId': userId,
          'userName': session?['username'],
          'languageId': api.config.defaultLanguageId,
        },
      );
      if (res.data is Map && res.data['status'] == 200) return null;
      return 'Server menolak komentar.';
    } catch (_) {
      return 'Gagal terhubung ke server. Coba lagi.';
    }
  }

  /// Profil dari server (`user/getUserProfile`); null bila belum login atau gagal.
  Future<Map<String, dynamic>?> fetchProfile() async {
    if (api.config.isStaging) return null;
    final session = await getSession();
    final userId = int.tryParse(session?['userId'] ?? '');
    if (userId == null) return null;
    try {
      final res = await api.post(
        'user/getUserProfile',
        data: {'userId': userId, 'communityId': api.config.communityId},
      );
      final data = _dataMap(res.data);
      final profile = data?['profile'];
      return profile is Map ? Map<String, dynamic>.from(profile) : <String, dynamic>{};
    } catch (_) {
      return null;
    }
  }

  /// Simpan profil ke server (`user/updateUserProfile`). Null = berhasil,
  /// selain itu pesan error. Tanpa login, profil hanya disimpan lokal.
  Future<String?> updateProfile({
    required String nickName,
    String? firstName,
    String? age,
    String? avatar,
  }) async {
    final session = await getSession();
    final role = session?['role'] ?? 'Pengguna';
    final userId = int.tryParse(session?['userId'] ?? '');
    if (api.config.isStaging) {
      await saveSession(username: nickName, role: role, userId: session?['userId']);
      return null;
    }
    if (userId == null) {
      return 'Masuk atau daftar terlebih dahulu agar profil tersimpan di server.';
    }
    try {
      final res = await api.post(
        'user/updateUserProfile',
        data: {
          'userId': userId,
          'userName': session?['username'],
          'communityId': api.config.communityId,
          'preferredLanguageId': api.config.defaultLanguageId,
          'geoLocation': false,
          'profile': {
            'nickName': nickName,
            if (firstName != null && firstName.isNotEmpty) 'firstName': firstName,
            if (age != null && age.isNotEmpty) 'age': age,
            if (avatar != null && avatar.isNotEmpty) 'avtaar': avatar,
          },
        },
      );
      if (res.data is Map && res.data['status'] == 200) {
        await saveSession(username: nickName, role: role, userId: session?['userId']);
        return null;
      }
      return 'Server menolak perubahan profil.';
    } on DioException catch (e) {
      if (e.response?.statusCode == 404) return 'Akun tidak ditemukan di server.';
      return 'Profil gagal disimpan. Periksa koneksi internet lalu coba lagi.';
    } catch (_) {
      return 'Profil gagal disimpan. Periksa koneksi internet lalu coba lagi.';
    }
  }

  /// Backend mengganti password dengan yang acak lalu mengirimnya lewat email;
  /// password lama langsung tidak berlaku. Null = berhasil, selain itu pesan error.
  Future<String?> forgotPassword(String userName) async {
    try {
      final res = await api.post(
        'user/forgotPassword',
        data: {
          'userName': userName,
          'communityId': [api.config.communityId],
        },
      );
      if (res.data is Map && res.data['status'] == 200) return null;
      return 'Permintaan reset kata sandi ditolak server.';
    } on DioException catch (e) {
      if (e.response?.statusCode == 404) return 'Nama pengguna tidak ditemukan.';
      return 'Permintaan gagal. Periksa koneksi internet lalu coba lagi.';
    } catch (_) {
      return 'Permintaan gagal. Periksa koneksi internet lalu coba lagi.';
    }
  }

  /// Null = berhasil, selain itu pesan error (kata sandi lama salah / pernah dipakai).
  Future<String?> resetPassword({
    required String userName,
    required String oldPassword,
    required String newPassword,
  }) async {
    try {
      final res = await api.post(
        'user/resetPassword',
        data: {
          'userName': userName,
          'communityId': api.config.communityId,
          'oldPassword': oldPassword,
          'newPassword': newPassword,
        },
      );
      if (res.data is Map && res.data['status'] == 200) return null;
      return 'Penggantian kata sandi ditolak server.';
    } on DioException catch (e) {
      if (e.response?.statusCode == 400) {
        return 'Kata sandi lama salah atau kata sandi baru pernah dipakai.';
      }
      if (e.response?.statusCode == 404) return 'Nama pengguna tidak ditemukan.';
      return 'Permintaan gagal. Periksa koneksi internet lalu coba lagi.';
    } catch (_) {
      return 'Permintaan gagal. Periksa koneksi internet lalu coba lagi.';
    }
  }

  Future<bool> login({
    required String username,
    required String password,
  }) async {
    if (!api.config.isStaging) {
      try {
        final res = await api.post(
          'user/userLogin',
          data: {
            'userName': username,
            'password': password,
            'communityId': api.config.communityId,
          },
        );
        if (res.data is Map && res.data['status'] == 200 && res.data['data'] is Map) {
          final data = res.data['data'] as Map<String, dynamic>;
          final token = data['token']?.toString();
          if (token != null && token.isNotEmpty) {
            api.setAuthToken(token);
          }
          await saveSession(
            username: data['userName']?.toString() ?? username,
            role: data['roleName']?.toString() ?? 'Pengguna',
            userId: data['userId']?.toString(),
            token: token,
          );
          return true;
        }
        return false;
      } catch (_) {
        return false;
      }
    }

    await saveSession(username: username, role: 'Pengguna');
    return true;
  }

  Future<Map<String, String>?> getSession() async {
    final prefs = await SharedPreferences.getInstance();
    final raw = prefs.getString(_userStorageKey);
    if (raw == null) return null;
    final map = jsonDecode(raw) as Map<String, dynamic>;
    final session = map.map((k, v) => MapEntry(k, v.toString()));
    final token = await _secureStorage.read(key: _tokenStorageKey);
    if (token != null && token.isNotEmpty) {
      session['token'] = token;
      api.setAuthToken(token);
    }
    return session;
  }

  Future<void> saveSession({
    required String username,
    required String role,
    String? userId,
    String? token,
  }) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString(
      _userStorageKey,
      jsonEncode({
        'username': username,
        'role': role,
        if (userId != null && userId.isNotEmpty) 'userId': userId,
      }),
    );
    if (token != null && token.isNotEmpty) {
      await _secureStorage.write(key: _tokenStorageKey, value: token);
    } else {
      await _secureStorage.delete(key: _tokenStorageKey);
    }
  }

  Future<void> clearSession() async {
    api.setAuthToken(null);
    final prefs = await SharedPreferences.getInstance();
    await prefs.remove(_userStorageKey);
    await _secureStorage.delete(key: _tokenStorageKey);
  }
}
