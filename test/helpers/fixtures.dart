import 'package:lapor_tbc_flutter/core/data/lapor_repository.dart';

ReportItem sampleReport({
  String id = '1',
  String category = 'Hambatan Layanan',
  String facilityName = 'Puskesmas',
  String region = 'Jakarta',
  String description = 'Contoh',
  String status = 'Open',
  String createdAt = '2026-01-01 00:00',
  String? imagePath,
}) {
  return ReportItem(
    id: id,
    category: category,
    facilityName: facilityName,
    region: region,
    description: description,
    status: status,
    createdAt: createdAt,
    imagePath: imagePath,
  );
}

FacilityItem sampleFacility({
  int id = 1,
  String name = 'Fasilitas',
  String region = 'Jakarta',
  String district = 'Pusat',
  String latitude = '-6.2',
  String longitude = '106.8',
  String? typeIcon,
}) {
  return FacilityItem(
    id: id,
    name: name,
    region: region,
    district: district,
    latitude: latitude,
    longitude: longitude,
    typeIcon: typeIcon,
  );
}
