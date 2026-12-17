-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: quan_ly_khach_san
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `bang_gia`
--

DROP TABLE IF EXISTS `bang_gia`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bang_gia` (
  `ma_bang_gia` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ten_bang_gia` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `loai_bang_gia` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ngay_bat_dau` date NOT NULL,
  `ngay_ket_thuc` date NOT NULL,
  `ma_loai_phong` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `he_so` double NOT NULL DEFAULT '1',
  PRIMARY KEY (`ma_bang_gia`),
  KEY `ma_loai_phong` (`ma_loai_phong`),
  CONSTRAINT `bang_gia_ibfk_1` FOREIGN KEY (`ma_loai_phong`) REFERENCES `loai_phong` (`ma`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bang_gia`
--

LOCK TABLES `bang_gia` WRITE;
/*!40000 ALTER TABLE `bang_gia` DISABLE KEYS */;
INSERT INTO `bang_gia` VALUES ('BG_CUOI_TUAN','Phụ thu cuối tuần','CUOI_TUAN','2026-01-01','2026-12-31',NULL,1.2),('BG_LE_TET','Mùa lễ hội','LE','2026-12-24','2026-12-31',NULL,1.5);
/*!40000 ALTER TABLE `bang_gia` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `chi_phi_nhap_kho`
--

DROP TABLE IF EXISTS `chi_phi_nhap_kho`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chi_phi_nhap_kho` (
  `id` int NOT NULL AUTO_INCREMENT,
  `ma_hang` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ten_hang` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `so_luong` int DEFAULT NULL,
  `don_gia` decimal(15,2) DEFAULT NULL,
  `thanh_tien` decimal(15,2) DEFAULT NULL,
  `ngay_nhap` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `chi_phi_nhap_kho`
--

LOCK TABLES `chi_phi_nhap_kho` WRITE;
/*!40000 ALTER TABLE `chi_phi_nhap_kho` DISABLE KEYS */;
INSERT INTO `chi_phi_nhap_kho` VALUES (1,'HH05','Bộ dao & kem cạo râu',100,20000.00,2000000.00,'2026-12-12 00:52:05');
/*!40000 ALTER TABLE `chi_phi_nhap_kho` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `chi_tiet_dat_phong`
--

DROP TABLE IF EXISTS `chi_tiet_dat_phong`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chi_tiet_dat_phong` (
  `id` int NOT NULL AUTO_INCREMENT,
  `ma_phieu` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `so_phong` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `gia_ap_dung` decimal(15,2) NOT NULL,
  `so_nguoi_lon` int NOT NULL DEFAULT '1',
  `so_tre_em` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `ma_phieu` (`ma_phieu`),
  KEY `so_phong` (`so_phong`),
  CONSTRAINT `chi_tiet_dat_phong_ibfk_1` FOREIGN KEY (`ma_phieu`) REFERENCES `phieu_dat_phong` (`ma_phieu`),
  CONSTRAINT `chi_tiet_dat_phong_ibfk_2` FOREIGN KEY (`so_phong`) REFERENCES `phong` (`so_phong`)
) ENGINE=InnoDB AUTO_INCREMENT=85 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `chi_tiet_dat_phong`
--

LOCK TABLES `chi_tiet_dat_phong` WRITE;
/*!40000 ALTER TABLE `chi_tiet_dat_phong` DISABLE KEYS */;
INSERT INTO `chi_tiet_dat_phong` VALUES (1,'DP240BFF','201',2000000.00,2,0),(2,'DPF477F5','202',2000000.00,2,0),(4,'DPFB0DB9','201',1000000.00,2,0),(5,'DP3FF18C','301',1000000.00,2,0),(6,'DPDA7988','202',1000000.00,2,0),(7,'DP616A41','101',1000000.00,2,0),(8,'DPAF1652','101',1000000.00,2,0),(9,'DP0B3C78','201',1000000.00,2,0),(10,'DP54EA53','301',1000000.00,2,0),(11,'DP533D07','101',1000000.00,2,0),(12,'DPDD1DAA','101',1000000.00,2,0),(13,'DPF33E41','202',1000000.00,2,0),(14,'DP3D2FFF','301',1000000.00,2,0),(15,'DPE33AAD','202',1000000.00,2,0),(16,'DP2C238E','101',1000000.00,2,0),(17,'DP018AE1','102',1000000.00,2,0),(18,'DP8E6DD9','201',1000000.00,2,0),(19,'DP2EDFB4','101',1000000.00,2,0),(20,'DP370696','101',1000000.00,2,0),(21,'DP370696','102',1000000.00,2,0),(22,'DP23D9B7','409',3600000.00,2,0),(23,'DP1A876A','204',1540000.00,2,0),(24,'DP9F1DE9','101',1100000.00,2,0),(25,'DP9F1DE9','102',1100000.00,2,0),(26,'DP9F1DE9','301',1100000.00,2,0),(27,'DP9F1DE9','201',1100000.00,2,0),(28,'DP9F1DE9','302',1100000.00,2,0),(29,'DP9F1DE9','310',1100000.00,2,0),(30,'DP9F1DE9','210',1100000.00,2,0),(31,'DPC91085','404',2400000.00,2,0),(32,'DPB89194','102',1200000.00,2,0),(33,'DP2CDC1E','105',1200000.00,2,0),(34,'DPC74A5E','104',1200000.00,2,0),(35,'DP508C7F','102',1200000.00,2,0),(36,'DPB09F73','408',4320000.00,2,0),(37,'DPD9B9AC','107',1680000.00,2,0),(38,'DP6D8B0A','101',1200000.00,2,0),(39,'DP1DCABD','108',1680000.00,2,0),(40,'DPFEC830','107',1680000.00,2,0),(41,'DPE681F0','206',2400000.00,2,0),(42,'DP67B7B2','109',1680000.00,2,0),(43,'DP2173D5','102',1200000.00,2,0),(44,'DP239FA9','101',1200000.00,2,0),(45,'DP1F2A45','104',1200000.00,2,0),(46,'DP9299B9','110',1680000.00,2,0),(47,'DPE71D7B','202',2400000.00,2,0),(48,'DPE71D7B','207',2400000.00,2,0),(49,'DPE71D7B','206',2400000.00,2,0),(50,'DP5ADFD9','204',1680000.00,2,0),(51,'DP5ADFD9','205',1680000.00,2,0),(52,'DP7CAF52','305',2400000.00,2,0),(53,'DP7CAF52','401',2400000.00,2,0),(54,'DP835B4C','301',4320000.00,2,0),(55,'DP835B4C','307',4320000.00,2,0),(56,'DPC3DDAC','106',2400000.00,2,0),(57,'DPC3DDAC','406',2400000.00,2,0),(58,'DPC3DDAC','409',2400000.00,2,0),(59,'DPC3DDAC','208',2400000.00,2,0),(60,'DPC3DDAC','209',2400000.00,2,0),(61,'DP87CF4F','210',2400000.00,2,0),(62,'DP87CF4F','303',2400000.00,2,0),(63,'DPB74431','104',600000.00,2,0),(64,'DP1093D8','102',1200000.00,2,0),(65,'DP1FBCCB','101',1000000.00,2,0),(66,'DPD67E1F','101',1200000.00,2,0),(67,'DPBAE1A9','101',1100000.00,2,0),(68,'DPF20676','102',1000000.00,2,0),(69,'DPF20676','101',1000000.00,2,0),(70,'DP5B1547','105',1000000.00,2,0),(71,'DP5B1547','104',1000000.00,2,0),(72,'DP0EFAA4','101',1200000.00,2,0),(73,'DP321FC1','107',1400000.00,2,0),(74,'DP321FC1','108',1400000.00,2,0),(75,'DP2903E7','101',1200000.00,2,0),(76,'DP8BE4E8','102',1100000.00,2,0),(77,'DP9E5638','101',1100000.00,1,0),(78,'DP9E5638','102',1100000.00,1,0),(79,'DP39A58B','101',1100000.00,2,0),(80,'DP1A802A','101',1100000.00,2,0),(81,'DPF3AC53','102',600000.00,2,0),(82,'DP1DB92A','101',1100000.00,2,0),(83,'DP741892','105',1100000.00,2,0),(84,'DP5E9D13','101',600000.00,2,0);
/*!40000 ALTER TABLE `chi_tiet_dat_phong` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cong_viec_phong`
--

DROP TABLE IF EXISTS `cong_viec_phong`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cong_viec_phong` (
  `ma_cv` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `so_phong` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `loai_cong_viec` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ma_nv_thuc_hien` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `trang_thai` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'CHO_GIAO',
  `uu_tien` tinyint(1) NOT NULL DEFAULT '0',
  `han_hoan_thanh` datetime DEFAULT NULL,
  `ghi_chu` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ket_qua` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`ma_cv`),
  KEY `so_phong` (`so_phong`),
  KEY `ma_nv_thuc_hien` (`ma_nv_thuc_hien`),
  CONSTRAINT `cong_viec_phong_ibfk_1` FOREIGN KEY (`so_phong`) REFERENCES `phong` (`so_phong`),
  CONSTRAINT `cong_viec_phong_ibfk_2` FOREIGN KEY (`ma_nv_thuc_hien`) REFERENCES `nhan_vien` (`ma_nv`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cong_viec_phong`
--

LOCK TABLES `cong_viec_phong` WRITE;
/*!40000 ALTER TABLE `cong_viec_phong` DISABLE KEYS */;
/*!40000 ALTER TABLE `cong_viec_phong` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `dat_coc`
--

DROP TABLE IF EXISTS `dat_coc`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dat_coc` (
  `ma_coc` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ma_phieu` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `so_tien` decimal(15,2) NOT NULL,
  `hinh_thuc` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `trang_thai` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `thoi_gian` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `ma_nv_thuc_hien` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ghi_chu` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`ma_coc`),
  KEY `ma_phieu` (`ma_phieu`),
  KEY `ma_nv_thuc_hien` (`ma_nv_thuc_hien`),
  CONSTRAINT `dat_coc_ibfk_1` FOREIGN KEY (`ma_phieu`) REFERENCES `phieu_dat_phong` (`ma_phieu`),
  CONSTRAINT `dat_coc_ibfk_2` FOREIGN KEY (`ma_nv_thuc_hien`) REFERENCES `nhan_vien` (`ma_nv`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `dat_coc`
--

LOCK TABLES `dat_coc` WRITE;
/*!40000 ALTER TABLE `dat_coc` DISABLE KEYS */;
INSERT INTO `dat_coc` VALUES ('DC0D4C38','DP3D2FFF',500000.00,'TIEN_MAT','DA_NHAN','2026-12-09 01:36:40','NV03',NULL),('DC107998','DP2C238E',500000.00,'TIEN_MAT','DA_NHAN','2026-12-09 01:49:31','NV03',NULL),('DC119B33','DPE71D7B',500000.00,'TIEN_MAT','DA_NHAN','2026-12-11 18:07:21','NV03',NULL),('DC1483B7','DPB89194',500000.00,'TIEN_MAT','DA_NHAN','2026-12-11 13:28:20','NV03',NULL),('DC1919D3','DPD9B9AC',500000.00,'TIEN_MAT','DA_NHAN','2026-12-11 14:32:52','NV03',NULL),('DC23E416','DPFEC830',500000.00,'TIEN_MAT','DA_NHAN','2026-12-11 14:43:11','NV03',NULL),('DC2455EE','DP370696',500000.00,'TIEN_MAT','DA_NHAN','2026-12-09 16:09:44','NV03',NULL),('DC257F9B','DPC3DDAC',2500000.00,'CHUYEN_KHOAN','DA_NHAN','2026-12-11 18:15:16','NV03',NULL),('DC283B1B','DP1A876A',500000.00,'TIEN_MAT','DA_NHAN','2026-12-10 01:00:45','NV03',NULL),('DC2DD691','DPF33E41',500000.00,'TIEN_MAT','DA_NHAN','2026-12-09 01:26:12','NV03',NULL),('DC2EF15F','DP87CF4F',500000.00,'TIEN_MAT','DA_NHAN','2026-12-11 18:19:10','NV03',NULL),('DC30274C','DP1A802A',500000.00,'TIEN_MAT','DA_NHAN','2026-12-17 21:10:31','NV03',NULL),('DC3B3D80','DPE681F0',500000.00,'TIEN_MAT','DA_NHAN','2026-12-11 14:43:39','NV03',NULL),('DC3BECE8','DP2EDFB4',500000.00,'TIEN_MAT','DA_NHAN','2026-12-09 15:41:30','NV03',NULL),('DC3D604D','DP67B7B2',500000.00,'TIEN_MAT','DA_NHAN','2026-12-11 14:45:09','NV03',NULL),('DC4755D6','DPDD1DAA',500000.00,'TIEN_MAT','DA_NHAN','2026-12-09 01:18:58','NV03',NULL),('DC518DCE','DP1DCABD',500000.00,'TIEN_MAT','DA_NHAN','2026-12-11 14:39:53','NV03',NULL),('DC57A761','DP508C7F',500000.00,'TIEN_MAT','DA_NHAN','2026-12-11 14:10:54','NV03',NULL),('DC59B0FB','DP240BFF',500000.00,'TIEN_MAT','DA_NHAN','2026-12-09 00:21:30','NV03',NULL),('DC5F8801','DP8E6DD9',500000.00,'TIEN_MAT','DA_NHAN','2026-12-09 01:56:01','NV03',NULL),('DC6139F3','DP9F1DE9',500000.00,'TIEN_MAT','DA_NHAN','2026-12-10 01:03:00','NV03',NULL),('DC777197','DP39A58B',10000000.00,'TIEN_MAT','DA_NHAN','2026-12-17 21:05:57','NV03',NULL),('DC7BBE66','DP8BE4E8',500000.00,'TIEN_MAT','DA_NHAN','2026-12-17 20:56:52','NV03',NULL),('DC8240DB','DP7CAF52',500000.00,'TIEN_MAT','DA_NHAN','2026-12-11 18:09:22','NV03',NULL),('DC8AC153','DPC74A5E',350000.00,'TIEN_MAT','DA_NHAN','2026-12-11 14:08:08','NV03',NULL),('DC8B0F98','DP54EA53',500000.00,'TIEN_MAT','DA_NHAN','2026-12-09 01:04:55','NV03',NULL),('DC8DA596','DPB09F73',500000.00,'TIEN_MAT','DA_NHAN','2026-12-11 14:19:36','NV03',NULL),('DC982647','DPC91085',500000.00,'TIEN_MAT','DA_NHAN','2026-12-11 13:27:32','NV03',NULL),('DCA17BEC','DP1F2A45',500000.00,'TIEN_MAT','DA_NHAN','2026-12-11 18:00:05','NV03',NULL),('DCA2AB29','DP2CDC1E',500000.00,'TIEN_MAT','DA_NHAN','2026-12-11 13:57:26','NV03',NULL),('DCA2EECE','DPAF1652',500000.00,'TIEN_MAT','DA_NHAN','2026-12-09 00:59:58','NV03',NULL),('DCA413DE','DP835B4C',500000.00,'TIEN_MAT','DA_NHAN','2026-12-11 18:10:36','NV03',NULL),('DCA513C7','DP0B3C78',500000.00,'TIEN_MAT','DA_NHAN','2026-12-09 01:03:34','NV03',NULL),('DCACA5C2','DP3FF18C',500000.00,'TIEN_MAT','DA_NHAN','2026-12-09 00:42:09','NV03',NULL),('DCB092B2','DP23D9B7',500000.00,'TIEN_MAT','DA_NHAN','2026-12-09 16:43:26','NV03',NULL),('DCBA3EF5','DPF477F5',500000.00,'TIEN_MAT','DA_NHAN','2026-12-09 00:21:48','NV03',NULL),('DCBACC1B','DP018AE1',500000.00,'TIEN_MAT','DA_NHAN','2026-12-09 01:52:30','NV03',NULL),('DCD1904D','DPFB0DB9',500000.00,'TIEN_MAT','DA_NHAN','2026-12-09 00:41:24','NV03',NULL),('DCD971F8','DP239FA9',500000.00,'TIEN_MAT','DA_NHAN','2026-12-11 17:48:00','NV03',NULL),('DCDABFE8','DP6D8B0A',500000.00,'TIEN_MAT','DA_NHAN','2026-12-11 14:37:22','NV03',NULL),('DCE20285','DP5ADFD9',500000.00,'CHUYEN_KHOAN','DA_NHAN','2026-12-11 18:08:23','NV03',NULL),('DCE5227E','DPE33AAD',500000.00,'TIEN_MAT','DA_NHAN','2026-12-09 01:36:50','NV03',NULL),('DCE561FE','DP9299B9',500000.00,'TIEN_MAT','DA_NHAN','2026-12-11 18:00:44','NV03',NULL),('DCE6CD1F','DPDA7988',500000.00,'TIEN_MAT','DA_NHAN','2026-12-09 00:42:46','NV03',NULL),('DCEAF290','DP9E5638',500000.00,'TIEN_MAT','DA_NHAN','2026-12-17 21:03:04','NV03',NULL),('DCEE11C3','DP2173D5',500000.00,'TIEN_MAT','DA_NHAN','2026-12-11 17:46:55','NV03',NULL),('DCF1E7D1','DP533D07',500000.00,'TIEN_MAT','DA_NHAN','2026-12-09 01:08:40','NV03',NULL),('DCF82A71','DP616A41',500000.00,'TIEN_MAT','DA_NHAN','2026-12-09 00:50:16','NV03',NULL);
/*!40000 ALTER TABLE `dat_coc` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `dich_vu`
--

DROP TABLE IF EXISTS `dich_vu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dich_vu` (
  `ma_dv` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ten_dv` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `don_vi` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `don_gia` decimal(15,2) NOT NULL,
  `ngung_su_dung` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`ma_dv`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `dich_vu`
--

LOCK TABLES `dich_vu` WRITE;
/*!40000 ALTER TABLE `dich_vu` DISABLE KEYS */;
INSERT INTO `dich_vu` VALUES ('DV01','Nước suối Lavie','Chai',20000.00,0),('DV02','Giặt ủi nhanh','Kg',50000.00,0),('DV03','Ăn sáng Buffet','Suất',150000.00,0),('DV04','Đưa đón sân bay','Lượt',300000.00,0);
/*!40000 ALTER TABLE `dich_vu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hoa_don`
--

DROP TABLE IF EXISTS `hoa_don`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `hoa_don` (
  `ma_hd` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ma_luu_tru` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ma_nv_lap` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ngay_lap` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `tien_phong` decimal(15,2) NOT NULL DEFAULT '0.00',
  `tien_dich_vu` decimal(15,2) NOT NULL DEFAULT '0.00',
  `tien_den_bu` decimal(15,2) NOT NULL DEFAULT '0.00',
  `phu_phi` decimal(15,2) NOT NULL DEFAULT '0.00',
  `giam_gia_hang_khach` decimal(15,2) NOT NULL DEFAULT '0.00',
  `giam_gia_khuyen_mai` decimal(15,2) NOT NULL DEFAULT '0.00',
  `vat` decimal(15,2) NOT NULL DEFAULT '0.00',
  `tien_da_coc` decimal(15,2) NOT NULL DEFAULT '0.00',
  `tong_thanh_toan` decimal(15,2) NOT NULL DEFAULT '0.00',
  `da_thanh_toan` decimal(15,2) NOT NULL DEFAULT '0.00',
  `trang_thai` varchar(25) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'CHUA_THANH_TOAN',
  PRIMARY KEY (`ma_hd`),
  KEY `ma_luu_tru` (`ma_luu_tru`),
  KEY `ma_nv_lap` (`ma_nv_lap`),
  CONSTRAINT `hoa_don_ibfk_1` FOREIGN KEY (`ma_luu_tru`) REFERENCES `luu_tru` (`ma_luu_tru`),
  CONSTRAINT `hoa_don_ibfk_2` FOREIGN KEY (`ma_nv_lap`) REFERENCES `nhan_vien` (`ma_nv`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hoa_don`
--

LOCK TABLES `hoa_don` WRITE;
/*!40000 ALTER TABLE `hoa_don` DISABLE KEYS */;
INSERT INTO `hoa_don` VALUES ('HD261141','LTBC2617','NV03','2026-12-11 14:21:46',4320000.00,0.00,0.00,0.00,432000.00,0.00,388800.00,500000.00,3776800.00,3776800.00,'DA_THANH_TOAN'),('HD27EC78','LT45B55B','NV03','2026-12-11 14:40:13',1680000.00,0.00,0.00,0.00,168000.00,0.00,151200.00,500000.00,1163200.00,1163200.00,'DA_THANH_TOAN'),('HD3CF305','LT68FAAC','NV03','2026-12-09 01:55:33',1000000.00,0.00,0.00,0.00,100000.00,0.00,90000.00,500000.00,490000.00,490000.00,'DA_THANH_TOAN'),('HD3FF471','LT41C8B2','NV03','2026-12-09 15:42:03',1000000.00,0.00,0.00,0.00,100000.00,0.00,90000.00,500000.00,490000.00,490000.00,'DA_THANH_TOAN'),('HD436AC1','LT9EBFE6','NV03','2026-12-10 01:01:56',1540000.00,0.00,0.00,0.00,154000.00,0.00,138600.00,500000.00,1024600.00,1024600.00,'DA_THANH_TOAN'),('HD4FA923','LT3E997C','NV03','2026-12-11 17:47:47',1680000.00,0.00,0.00,0.00,168000.00,0.00,151200.00,500000.00,1163200.00,1163200.00,'DA_THANH_TOAN'),('HD5B2041','LT47D4C3','NV03','2026-12-09 00:45:40',1000000.00,0.00,0.00,0.00,0.00,0.00,100000.00,500000.00,600000.00,600000.00,'DA_THANH_TOAN'),('HD5CCF29','LT140326','NV03','2026-12-09 01:00:19',1000000.00,0.00,0.00,0.00,0.00,0.00,100000.00,500000.00,600000.00,600000.00,'DA_THANH_TOAN'),('HD5D6C0B','LTBE345C','NV03','2026-12-10 01:03:42',7700000.00,0.00,0.00,0.00,770000.00,0.00,693000.00,500000.00,7123000.00,7123000.00,'DA_THANH_TOAN'),('HD5E4E20','LTE8435C','NV03','2026-12-09 01:29:03',1000000.00,0.00,0.00,0.00,100000.00,0.00,90000.00,500000.00,490000.00,490000.00,'DA_THANH_TOAN'),('HD655315','LTC55913','NV03','2026-12-09 01:27:07',1000000.00,0.00,0.00,0.00,0.00,0.00,100000.00,500000.00,600000.00,600000.00,'DA_THANH_TOAN'),('HD6E85CE','LTE3F9EC','NV03','2026-12-09 01:18:01',1000000.00,0.00,0.00,0.00,0.00,0.00,100000.00,500000.00,600000.00,600000.00,'DA_THANH_TOAN'),('HD79619F','LT01F4B7','NV03','2026-12-09 01:55:27',1000000.00,0.00,0.00,0.00,100000.00,200000.00,70000.00,500000.00,270000.00,270000.00,'DA_THANH_TOAN'),('HD7C1BF5','LT656D70','NV03','2026-12-11 14:37:59',1200000.00,0.00,0.00,0.00,120000.00,0.00,108000.00,500000.00,688000.00,688000.00,'DA_THANH_TOAN'),('HD83A9E0','LTE8E4CE','NV03','2026-12-10 00:53:59',3600000.00,0.00,0.00,0.00,360000.00,0.00,324000.00,500000.00,3064000.00,3064000.00,'DA_THANH_TOAN'),('HD91DA2A','LTDBBECB','NV03','2026-12-11 17:48:28',1200000.00,0.00,0.00,0.00,0.00,0.00,120000.00,500000.00,820000.00,820000.00,'DA_THANH_TOAN'),('HD95815F','LT4914D3','NV03','2026-12-09 01:55:19',1000000.00,0.00,0.00,0.00,100000.00,0.00,90000.00,500000.00,490000.00,490000.00,'DA_THANH_TOAN'),('HD9DD5E7','LTF04354','NV03','2026-12-11 14:03:01',1200000.00,1200000.00,0.00,100000.00,250000.00,0.00,225000.00,500000.00,1975000.00,688000.00,'MOT_PHAN'),('HDA160B7','LT07F51E','NV03','2026-12-11 14:44:31',1680000.00,0.00,0.00,0.00,168000.00,0.00,151200.00,500000.00,1163200.00,1163200.00,'DA_THANH_TOAN'),('HDA35082','LT1CBEA9','NV03','2026-12-11 14:08:57',1200000.00,100000.00,0.00,0.00,0.00,0.00,130000.00,350000.00,1080000.00,1080000.00,'DA_THANH_TOAN'),('HDA46EA9','LT24FE2B','NV03','2026-12-11 17:47:39',1200000.00,0.00,0.00,0.00,0.00,0.00,120000.00,500000.00,820000.00,820000.00,'DA_THANH_TOAN'),('HDAC4967','LT1FF7D6','NV03','2026-12-09 00:45:30',1000000.00,0.00,0.00,0.00,0.00,0.00,100000.00,500000.00,600000.00,600000.00,'DA_THANH_TOAN'),('HDBC83F8','LTA9D5E3','NV03','2026-12-10 01:01:20',1000000.00,0.00,0.00,0.00,100000.00,0.00,90000.00,500000.00,490000.00,490000.00,'DA_THANH_TOAN'),('HDC0E18B','LTFFA6CD','NV03','2026-12-09 01:55:37',1000000.00,0.00,0.00,0.00,100000.00,0.00,90000.00,500000.00,490000.00,490000.00,'DA_THANH_TOAN'),('HDC9F8CF','LTA58FF3','NV03','2026-12-09 01:28:25',1000000.00,0.00,0.00,0.00,100000.00,0.00,90000.00,500000.00,490000.00,490000.00,'DA_THANH_TOAN'),('HDD1C58D','LT2B7DA8','NV03','2026-12-09 01:30:34',1000000.00,0.00,0.00,0.00,100000.00,0.00,90000.00,500000.00,490000.00,490000.00,'DA_THANH_TOAN'),('HDD29CDB','LT67CB6D','NV03','2026-12-11 13:27:53',2400000.00,0.00,0.00,0.00,240000.00,0.00,216000.00,500000.00,1876000.00,1876000.00,'DA_THANH_TOAN'),('HDD907A6','LT643194','NV03','2026-12-11 14:12:33',1200000.00,100000.00,0.00,0.00,0.00,0.00,130000.00,500000.00,930000.00,930000.00,'DA_THANH_TOAN'),('HDDC1B29','LT780C75','NV03','2026-12-09 16:22:08',2000000.00,0.00,0.00,0.00,200000.00,0.00,180000.00,500000.00,1480000.00,1480000.00,'DA_THANH_TOAN'),('HDDV1DCC','LTF4A05B','NV03','2026-12-17 22:00:37',0.00,0.00,0.00,600000.00,90000.00,0.00,51000.00,0.00,561000.00,561000.00,'DA_THANH_TOAN'),('HDDV229F','LTCDE85B','NV03','2026-12-12 20:34:18',0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,'DA_THANH_TOAN'),('HDDV251B','LTAB0174','NV03','2026-12-11 18:08:58',0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,'DA_THANH_TOAN'),('HDDV31DE','LT98672A','NV03','2026-12-11 18:09:03',0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,'DA_THANH_TOAN'),('HDDV6741','LT593BF0','NV03','2026-12-12 20:33:40',0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,'DA_THANH_TOAN'),('HDDV8375','LT762B1B','NV03','2026-12-17 22:00:58',0.00,0.00,0.00,1000000.00,150000.00,0.00,85000.00,0.00,935000.00,935000.00,'DA_THANH_TOAN'),('HDDV92E4','LT25523C','NV03','2026-12-11 18:08:42',0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,'DA_THANH_TOAN'),('HDDV982D','LT53A4BB','NV03','2026-12-12 20:42:40',0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,'DA_THANH_TOAN'),('HDDVB18B','LT37520A','NV03','2026-12-11 18:08:52',0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,'DA_THANH_TOAN'),('HDDVB2C6','LT24D31B','NV03','2026-12-11 18:11:36',0.00,200000.00,0.00,0.00,30000.00,0.00,17000.00,0.00,187000.00,187000.00,'DA_THANH_TOAN'),('HDDVB46E','LT219007','NV03','2026-12-12 20:00:56',0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,'DA_THANH_TOAN'),('HDDVDD22','LTDD704D','NV03','2026-12-11 18:10:02',0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,'DA_THANH_TOAN'),('HDDVF33F','LT29A9F0','NV03','2026-12-17 21:43:46',0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,'DA_THANH_TOAN'),('HDE1EF5F','LT3E997C','NV03','2026-12-11 14:48:38',1680000.00,1200000.00,0.00,100000.00,298000.00,0.00,268200.00,500000.00,2450200.00,2400000.00,'MOT_PHAN'),('HDF79709','LT1129FC','NV03','2026-12-09 00:45:14',1000000.00,0.00,0.00,0.00,0.00,0.00,100000.00,500000.00,600000.00,600000.00,'DA_THANH_TOAN'),('HDFAD772','LTF04354','NV03','2026-12-11 14:05:49',1200000.00,0.00,0.00,0.00,120000.00,0.00,108000.00,500000.00,688000.00,688000.00,'DA_THANH_TOAN'),('HDP14F6C','LT593BF0','NV03','2026-12-12 20:08:29',1100000.00,0.00,0.00,0.00,165000.00,0.00,93500.00,0.00,1028500.00,1028500.00,'DA_THANH_TOAN'),('HDP1C3BA','LTDD704D','NV03','2026-12-11 18:09:32',4800000.00,0.00,0.00,0.00,720000.00,0.00,408000.00,500000.00,3988000.00,3988000.00,'DA_THANH_TOAN'),('HDP4D793','LT29A9F0','NV03','2026-12-17 21:17:59',1100000.00,0.00,0.00,0.00,165000.00,0.00,93500.00,0.00,1028500.00,1028500.00,'DA_THANH_TOAN'),('HDP4EFBB','LTCDE85B','NV03','2026-12-12 20:31:34',1200000.00,0.00,0.00,0.00,180000.00,0.00,102000.00,0.00,1122000.00,1122000.00,'DA_THANH_TOAN'),('HDP7BEDB','LT25523C','NV03','2026-12-11 18:08:32',3360000.00,0.00,0.00,0.00,336000.00,0.00,302400.00,500000.00,2826400.00,2826400.00,'DA_THANH_TOAN'),('HDP93F97','LT219007','NV03','2026-12-12 19:54:20',1000000.00,0.00,0.00,0.00,150000.00,0.00,85000.00,0.00,935000.00,935000.00,'DA_THANH_TOAN'),('HDP9CBA6','LTA5B929','NV03','2026-12-17 21:08:42',1100000.00,0.00,0.00,0.00,165000.00,0.00,93500.00,10000000.00,0.00,0.00,'DA_THANH_TOAN'),('HDPA2D9E','LTF4A05B','NV03','2026-12-12 17:19:18',600000.00,0.00,0.00,0.00,90000.00,0.00,51000.00,0.00,561000.00,561000.00,'DA_THANH_TOAN'),('HDPA672B','LT762B1B','NV03','2026-12-12 20:11:31',2000000.00,0.00,0.00,0.00,300000.00,0.00,170000.00,0.00,1870000.00,1870000.00,'DA_THANH_TOAN'),('HDPD23E9','LT53A4BB','NV03','2026-12-12 20:42:36',1200000.00,0.00,0.00,0.00,180000.00,0.00,102000.00,0.00,1122000.00,1122000.00,'DA_THANH_TOAN'),('HDPF721E','LT24D31B','NV03','2026-12-11 18:10:49',8640000.00,0.00,0.00,0.00,1296000.00,0.00,734400.00,500000.00,7578400.00,7578400.00,'DA_THANH_TOAN'),('HDPFF003','LT8FF68B','NV03','2026-12-17 22:01:40',1100000.00,0.00,0.00,0.00,165000.00,0.00,93500.00,0.00,1028500.00,1028500.00,'DA_THANH_TOAN');
/*!40000 ALTER TABLE `hoa_don` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `khach_hang`
--

DROP TABLE IF EXISTS `khach_hang`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `khach_hang` (
  `ma_kh` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ho_ten` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ngay_sinh` date DEFAULT NULL,
  `gioi_tinh` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `cccd` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `passport` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `quoc_tich` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT 'Việt Nam',
  `so_dien_thoai` varchar(15) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `dia_chi` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `hang_khach` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'THUONG',
  `tong_chi_tieu` decimal(15,2) NOT NULL DEFAULT '0.00',
  `muc_danh_sach_den` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ly_do_danh_sach_den` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`ma_kh`),
  UNIQUE KEY `cccd` (`cccd`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `khach_hang`
--

LOCK TABLES `khach_hang` WRITE;
/*!40000 ALTER TABLE `khach_hang` DISABLE KEYS */;
INSERT INTO `khach_hang` VALUES ('KH01','Nguyễn Minh Anh','1995-05-12','Nữ','001195001122',NULL,'Việt Nam','0912345678','minhanh@gmail.com','Hà Nội','VIP',74478000.00,NULL,NULL),('KH02','Trần Quốc Bảo','1990-08-20','Nam','001090003344',NULL,'Việt Nam','0987654321','quocbao@gmail.com','TP.HCM','THUONG',2000000.00,NULL,NULL),('KH052EF2','Nguyễn Hữu Hoàn','2007-01-01','Nam','024073987367','','Việt Nam','0123456789','phamhoan@gmai.com','Hà đông - hà nội','VANG',0.00,NULL,NULL),('KH1DCD41','abc','1995-01-01','Nam','123456789876','','Việt Nam','0987654321','','','THUONG',0.00,NULL,NULL),('KH38E982','bo','1995-01-01','Nam','123456789012','','Việt Nam','0999999999','','','VANG',0.00,NULL,NULL),('KH66DDD7','111','1995-01-01','Nam','1233456789010','','Việt Nam','0987654312','','','THUONG',0.00,NULL,NULL),('KH7522ED','t','1995-01-01','Nam','111111111111','','Việt Nam','0987654321','','','VIP',0.00,NULL,NULL),('KH7839C0','Nguyễn Ngọc Tùng','1995-01-01',NULL,'',NULL,'Việt Nam','0123456789','','','THUONG',0.00,NULL,NULL),('KHB01220','gdb','1995-01-01','Nam','123456789987','','Việt Nam','0987654321','','','THUONG',0.00,NULL,NULL),('KHBA2EE3','tunv','1995-01-01','Nam','000000000000','','Việt Nam','0000000000','','','VANG',0.00,NULL,NULL),('KHBD583F','h','1995-01-01','Nam','098098098098','','Việt Nam','0987654321','','','THUONG',0.00,NULL,NULL),('KHCB90BB','nguyễn ngọc tùng 1','1995-01-01','Nam','098765432112','','Việt Nam','0987654321','','','VIP',0.00,NULL,NULL);
/*!40000 ALTER TABLE `khach_hang` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `khach_o_cung`
--

DROP TABLE IF EXISTS `khach_o_cung`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `khach_o_cung` (
  `id` int NOT NULL AUTO_INCREMENT,
  `ma_luu_tru` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ho_ten` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nam_sinh` int NOT NULL,
  `loai_giay_to` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `so_giay_to` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `ma_luu_tru` (`ma_luu_tru`),
  CONSTRAINT `khach_o_cung_ibfk_1` FOREIGN KEY (`ma_luu_tru`) REFERENCES `luu_tru` (`ma_luu_tru`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `khach_o_cung`
--

LOCK TABLES `khach_o_cung` WRITE;
/*!40000 ALTER TABLE `khach_o_cung` DISABLE KEYS */;
/*!40000 ALTER TABLE `khach_o_cung` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `kho_hang`
--

DROP TABLE IF EXISTS `kho_hang`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `kho_hang` (
  `ma_hang` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ten_hang` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `don_vi` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ton_kho` int NOT NULL DEFAULT '0',
  `muc_toi_thieu` int NOT NULL DEFAULT '10',
  PRIMARY KEY (`ma_hang`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `kho_hang`
--

LOCK TABLES `kho_hang` WRITE;
/*!40000 ALTER TABLE `kho_hang` DISABLE KEYS */;
INSERT INTO `kho_hang` VALUES ('HH01','Nước suối Lavie 500ml','Chai',152,30),('HH02','Khăn tắm trắng lớn','Cái',45,20),('HH03','Bộ bàn chải & kem đánh răng','Bộ',12,25),('HH04','Dầu gội & sữa tắm mini','Chai',80,30),('HH05','Bộ dao & kem cạo râu','Cái',99,10);
/*!40000 ALTER TABLE `kho_hang` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `khuyen_mai`
--

DROP TABLE IF EXISTS `khuyen_mai`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `khuyen_mai` (
  `ma_km` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ten_km` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `phan_tram_giam` double NOT NULL,
  `ngay_bat_dau` date NOT NULL,
  `ngay_ket_thuc` date NOT NULL,
  `trang_thai` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`ma_km`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `khuyen_mai`
--

LOCK TABLES `khuyen_mai` WRITE;
/*!40000 ALTER TABLE `khuyen_mai` DISABLE KEYS */;
INSERT INTO `khuyen_mai` VALUES ('KM10','Giảm 10% khách hàng mới',10,'2026-01-01','2026-12-31',1),('KM20','Ưu đãi cuối năm 20%',20,'2026-12-01','2026-12-31',1);
/*!40000 ALTER TABLE `khuyen_mai` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `kiem_tra_phong`
--

DROP TABLE IF EXISTS `kiem_tra_phong`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `kiem_tra_phong` (
  `ma_kiem_tra` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ma_luu_tru` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `so_phong` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ma_nv_kiem_tra` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `thoi_gian` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `ket_luan` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`ma_kiem_tra`),
  KEY `ma_luu_tru` (`ma_luu_tru`),
  KEY `so_phong` (`so_phong`),
  CONSTRAINT `kiem_tra_phong_ibfk_1` FOREIGN KEY (`ma_luu_tru`) REFERENCES `luu_tru` (`ma_luu_tru`),
  CONSTRAINT `kiem_tra_phong_ibfk_2` FOREIGN KEY (`so_phong`) REFERENCES `phong` (`so_phong`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `kiem_tra_phong`
--

LOCK TABLES `kiem_tra_phong` WRITE;
/*!40000 ALTER TABLE `kiem_tra_phong` DISABLE KEYS */;
/*!40000 ALTER TABLE `kiem_tra_phong` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `lich_su_doi_phong`
--

DROP TABLE IF EXISTS `lich_su_doi_phong`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `lich_su_doi_phong` (
  `id` int NOT NULL AUTO_INCREMENT,
  `ma_luu_tru` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `phong_cu` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `phong_moi` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ngay_doi` date NOT NULL,
  `chenh_lech_gia` decimal(15,2) NOT NULL DEFAULT '0.00',
  `ly_do` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ma_nv` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  KEY `ma_luu_tru` (`ma_luu_tru`),
  KEY `phong_cu` (`phong_cu`),
  KEY `phong_moi` (`phong_moi`),
  CONSTRAINT `lich_su_doi_phong_ibfk_1` FOREIGN KEY (`ma_luu_tru`) REFERENCES `luu_tru` (`ma_luu_tru`),
  CONSTRAINT `lich_su_doi_phong_ibfk_2` FOREIGN KEY (`phong_cu`) REFERENCES `phong` (`so_phong`),
  CONSTRAINT `lich_su_doi_phong_ibfk_3` FOREIGN KEY (`phong_moi`) REFERENCES `phong` (`so_phong`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lich_su_doi_phong`
--

LOCK TABLES `lich_su_doi_phong` WRITE;
/*!40000 ALTER TABLE `lich_su_doi_phong` DISABLE KEYS */;
INSERT INTO `lich_su_doi_phong` VALUES (1,'LT68FAAC','201','301','2026-12-09',0.00,'kkk','NV03'),(2,'LTA5B929','102','101','2026-12-17',0.00,'deo thich','NV03');
/*!40000 ALTER TABLE `lich_su_doi_phong` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `loai_phong`
--

DROP TABLE IF EXISTS `loai_phong`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `loai_phong` (
  `ma` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ten` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `suc_chua` int NOT NULL,
  `gia_dem` decimal(15,2) NOT NULL,
  `gia_gio` decimal(15,2) DEFAULT '0.00',
  `tien_nghi` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ngung_su_dung` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`ma`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `loai_phong`
--

LOCK TABLES `loai_phong` WRITE;
/*!40000 ALTER TABLE `loai_phong` DISABLE KEYS */;
INSERT INTO `loai_phong` VALUES ('DLX','Deluxe',3,1000000.00,220000.00,'WiFi, TV, Bồn tắm, Ban công',0),('STD','Standard',2,500000.00,120000.00,'WiFi, TV, Điều hòa',0),('SUP','Superior',2,700000.00,160000.00,'WiFi, TV, Điều hòa, Bàn làm việc',0),('SUT','Suite',4,1800000.00,350000.00,'WiFi, Smart TV, Phòng khách, Bồn tắm',0);
/*!40000 ALTER TABLE `loai_phong` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `luu_tru`
--

DROP TABLE IF EXISTS `luu_tru`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `luu_tru` (
  `ma_luu_tru` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ma_phieu` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `thoi_gian_nhan_thuc_te` datetime NOT NULL,
  `thoi_gian_tra_du_kien` datetime NOT NULL,
  `thoi_gian_tra_thuc_te` datetime DEFAULT NULL,
  `trang_thai` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'DANG_O',
  `so_the_khoa` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ma_nv_check_in` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`ma_luu_tru`),
  UNIQUE KEY `ma_phieu` (`ma_phieu`),
  KEY `ma_nv_check_in` (`ma_nv_check_in`),
  CONSTRAINT `luu_tru_ibfk_1` FOREIGN KEY (`ma_phieu`) REFERENCES `phieu_dat_phong` (`ma_phieu`),
  CONSTRAINT `luu_tru_ibfk_2` FOREIGN KEY (`ma_nv_check_in`) REFERENCES `nhan_vien` (`ma_nv`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `luu_tru`
--

LOCK TABLES `luu_tru` WRITE;
/*!40000 ALTER TABLE `luu_tru` DISABLE KEYS */;
INSERT INTO `luu_tru` VALUES ('LT01F4B7','DP2C238E','2026-12-09 01:49:36','2026-12-11 12:00:00','2026-12-09 01:55:27','DA_TRA_PHONG','K101','NV03'),('LT07F51E','DPFEC830','2026-12-11 14:44:16','2026-12-13 12:00:00','2026-12-11 14:44:31','DA_TRA_PHONG','K107','NV03'),('LT1129FC','DP3FF18C','2026-12-09 00:42:58','2026-12-11 12:00:00','2026-12-09 00:45:14','DA_TRA_PHONG','K101','NV03'),('LT140326','DPAF1652','2026-12-09 01:00:12','2026-12-11 12:00:00','2026-12-09 01:00:19','DA_TRA_PHONG','K101','NV03'),('LT1CBEA9','DPC74A5E','2026-12-11 14:08:15','2026-12-13 12:00:00','2026-12-11 14:08:57','DA_TRA_PHONG','K104','NV03'),('LT1FF7D6','DPDA7988','2026-12-09 00:42:55','2026-12-11 12:00:00','2026-12-09 00:45:30','DA_TRA_PHONG','K101','NV03'),('LT219007','DP1FBCCB','2026-12-12 19:54:20','2026-12-18 12:00:00','2026-12-12 20:00:56','DA_TRA_PHONG','K101','NV03'),('LT24D31B','DP835B4C','2026-12-11 18:10:48','2026-12-13 12:00:00','2026-12-11 18:11:36','DA_TRA_PHONG','K301-K307','NV03'),('LT24FE2B','DP2173D5','2026-12-11 17:47:07','2026-12-13 12:00:00','2026-12-11 17:47:39','DA_TRA_PHONG','K102','NV03'),('LT25523C','DP5ADFD9','2026-12-11 18:08:31','2026-12-13 12:00:00','2026-12-11 18:08:42','DA_TRA_PHONG','K204-K205','NV03'),('LT29A9F0','DP1DB92A','2026-12-17 21:17:59','2026-12-19 12:00:00','2026-12-17 21:43:46','DA_TRA_PHONG','K101','NV03'),('LT2B7DA8','DP54EA53','2026-12-09 01:05:05','2026-12-11 12:00:00','2026-12-09 01:30:34','DA_TRA_PHONG','K101','NV03'),('LT37520A','DPE71D7B','2026-12-11 18:07:33','2026-12-13 12:00:00','2026-12-11 18:08:52','DA_TRA_PHONG','K202-K207-K206','NV03'),('LT3E997C','DP67B7B2','2026-12-11 14:45:17','2026-12-13 12:00:00','2026-12-11 17:47:47','DA_TRA_PHONG','K109','NV03'),('LT41C8B2','DP2EDFB4','2026-12-09 15:41:57','2026-12-11 12:00:00','2026-12-09 15:42:03','DA_TRA_PHONG','K101','NV03'),('LT45B55B','DP1DCABD','2026-12-11 14:40:07','2026-12-13 12:00:00','2026-12-11 14:40:13','DA_TRA_PHONG','K108','NV03'),('LT47D4C3','DPFB0DB9','2026-12-09 00:41:57','2026-12-11 12:00:00','2026-12-09 00:45:40','DA_TRA_PHONG','K101','NV03'),('LT4914D3','DP018AE1','2026-12-09 01:52:55','2026-12-11 12:00:00','2026-12-09 01:55:19','DA_TRA_PHONG','K102','NV03'),('LT53A4BB','DP2903E7','2026-12-12 20:42:36','2026-12-14 12:00:00','2026-12-12 20:42:40','DA_TRA_PHONG','K101','NV03'),('LT593BF0','DPBAE1A9','2026-12-12 20:08:29','2026-12-22 12:00:00','2026-12-12 20:33:40','DA_TRA_PHONG','K101','NV03'),('LT643194','DP508C7F','2026-12-11 14:11:01','2026-12-13 12:00:00','2026-12-11 14:12:33','DA_TRA_PHONG','K102','NV03'),('LT656D70','DP6D8B0A','2026-12-11 14:37:42','2026-12-13 12:00:00','2026-12-11 14:37:59','DA_TRA_PHONG','K101','NV03'),('LT67CB6D','DPC91085','2026-12-11 13:27:45','2026-12-13 12:00:00','2026-12-11 13:27:53','DA_TRA_PHONG','K404','NV03'),('LT68FAAC','DP3D2FFF','2026-12-09 01:37:07','2026-12-11 12:00:00','2026-12-09 01:55:33','DA_TRA_PHONG','K101','NV03'),('LT762B1B','DP5B1547','2026-12-12 20:11:31','2026-12-16 12:00:00','2026-12-17 22:00:58','DA_TRA_PHONG','K105-K104','NV03'),('LT780C75','DP370696','2026-12-09 16:09:54','2026-12-11 12:00:00','2026-12-09 16:22:08','DA_TRA_PHONG','K101-K102','NV03'),('LT8FF68B','DP741892','2026-12-17 22:01:40','2026-12-19 12:00:00',NULL,'DANG_O','K105','NV03'),('LT98672A','DP1F2A45','2026-12-11 18:00:18','2026-12-13 12:00:00','2026-12-11 18:09:03','DA_TRA_PHONG','K104','NV03'),('LT9EBFE6','DP1A876A','2026-12-10 01:00:52','2026-12-12 12:00:00','2026-12-10 01:01:56','DA_TRA_PHONG','K204','NV03'),('LTA58FF3','DPDD1DAA','2026-12-09 01:19:06','2026-12-11 12:00:00','2026-12-09 01:28:25','DA_TRA_PHONG','K101','NV03'),('LTA5B929','DP39A58B','2026-12-17 21:08:42','2026-12-20 12:00:00',NULL,'DANG_O','K102','NV03'),('LTA9D5E3','DP8E6DD9','2026-12-09 01:56:14','2026-12-11 12:00:00','2026-12-10 01:01:20','DA_TRA_PHONG','K201','NV03'),('LTAB0174','DP9299B9','2026-12-11 18:00:51','2026-12-13 12:00:00','2026-12-11 18:08:58','DA_TRA_PHONG','K110','NV03'),('LTBC2617','DPB09F73','2026-12-11 14:19:53','2026-12-13 12:00:00','2026-12-11 14:21:46','DA_TRA_PHONG','K408','NV03'),('LTBE345C','DP9F1DE9','2026-12-10 01:03:21','2026-12-12 12:00:00','2026-12-10 01:03:42','DA_TRA_PHONG','K101-K102-K301-K201-K302-K310-K210','NV03'),('LTC55913','DPF33E41','2026-12-09 01:26:30','2026-12-11 12:00:00','2026-12-09 01:27:07','DA_TRA_PHONG','K101','NV03'),('LTCDE85B','DP0EFAA4','2026-12-12 20:31:34','2026-12-14 12:00:00','2026-12-12 20:34:18','DA_TRA_PHONG','K101','NV03'),('LTDBBECB','DP239FA9','2026-12-11 17:48:11','2026-12-13 12:00:00','2026-12-11 17:48:28','DA_TRA_PHONG','K101','NV03'),('LTDD704D','DP7CAF52','2026-12-11 18:09:32','2026-12-13 12:00:00','2026-12-11 18:10:02','DA_TRA_PHONG','K305-K401','NV03'),('LTE3F9EC','DP533D07','2026-12-09 01:09:03','2026-12-11 12:00:00','2026-12-09 01:18:01','DA_TRA_PHONG','K101','NV03'),('LTE8435C','DP0B3C78','2026-12-09 01:04:01','2026-12-11 12:00:00','2026-12-09 01:29:03','DA_TRA_PHONG','K101','NV03'),('LTE8E4CE','DP23D9B7','2026-12-10 00:46:54','2026-12-11 12:00:00','2026-12-10 00:53:59','DA_TRA_PHONG','K409','NV03'),('LTF04354','DP2CDC1E','2026-12-11 14:02:08','2026-12-13 12:00:00','2026-12-11 14:05:49','DA_TRA_PHONG','K105','NV03'),('LTF4A05B','DPB74431','2026-12-12 17:19:18','2026-12-14 12:00:00','2026-12-17 22:00:37','DA_TRA_PHONG','K104','NV03'),('LTFFA6CD','DPE33AAD','2026-12-09 01:37:02','2026-12-11 12:00:00','2026-12-09 01:55:37','DA_TRA_PHONG','K101','NV03');
/*!40000 ALTER TABLE `luu_tru` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `nhan_vien`
--

DROP TABLE IF EXISTS `nhan_vien`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `nhan_vien` (
  `ma_nv` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ho_ten` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `so_dien_thoai` varchar(15) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `cccd` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `bo_phan` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `vai_tro` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `luong_co_ban` decimal(15,2) NOT NULL DEFAULT '8000000.00',
  `phu_cap` decimal(15,2) NOT NULL DEFAULT '0.00',
  `ngay_vao_lam` date NOT NULL,
  `dang_lam_viec` tinyint(1) NOT NULL DEFAULT '1',
  `thuoc_tinh_rieng` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`ma_nv`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `nhan_vien`
--

LOCK TABLES `nhan_vien` WRITE;
/*!40000 ALTER TABLE `nhan_vien` DISABLE KEYS */;
INSERT INTO `nhan_vien` VALUES ('NV01','Nguyễn Ngọc Tùng','0901000001','admin@hotel.vn','001090000001','IT','ADMIN',15000000.00,2000000.00,'2024-01-01',1,'SUPER'),('NV02','Nguyễn Hoàng Sơn','0901000002','ql@hotel.vn','001090000002','Ban Giám Đốc','QUAN_LY',20000000.00,3000000.00,'2024-01-01',1,'50000000'),('NV03','Nguyễn Hữu Hoàn','0901000003','letan@hotel.vn','001090000003','Tiền Sảnh','LE_TAN',9000000.00,1000000.00,'2024-06-01',1,'Tiếng Anh'),('NV04','Phạm Gia Huy','0901000004','buong@hotel.vn','001090000004','Buồng Phòng','BUONG_PHONG',7500000.00,500000.00,'2024-06-01',1,'12'),('NV05','Hồ Sỹ Chiến','0901000099',NULL,NULL,'Nhân viên buồng phòng','BUONG_PHONG',8000000.00,0.00,'2026-12-12',1,NULL);
/*!40000 ALTER TABLE `nhan_vien` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `nhat_ky_he_thong`
--

DROP TABLE IF EXISTS `nhat_ky_he_thong`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `nhat_ky_he_thong` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `thoi_diem` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `ten_dang_nhap` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `hanh_dong` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `doi_tuong` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `nhat_ky_he_thong`
--

LOCK TABLES `nhat_ky_he_thong` WRITE;
/*!40000 ALTER TABLE `nhat_ky_he_thong` DISABLE KEYS */;
/*!40000 ALTER TABLE `nhat_ky_he_thong` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `nhat_ky_phong`
--

DROP TABLE IF EXISTS `nhat_ky_phong`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `nhat_ky_phong` (
  `id` int NOT NULL AUTO_INCREMENT,
  `so_phong` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `tu_trang_thai` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `den_trang_thai` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `vai_tro` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ghi_chu` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `thoi_gian` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=249 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `nhat_ky_phong`
--

LOCK TABLES `nhat_ky_phong` WRITE;
/*!40000 ALTER TABLE `nhat_ky_phong` DISABLE KEYS */;
INSERT INTO `nhat_ky_phong` VALUES (1,'201','TRONG','DA_DAT','LE_TAN','Đặt phòng DPFB0DB9','2026-12-08 17:41:24'),(2,'301','TRONG','DA_DAT','LE_TAN','Đặt phòng DP3FF18C','2026-12-08 17:42:09'),(3,'202','TRONG','DA_DAT','LE_TAN','Đặt phòng DPDA7988','2026-12-08 17:42:45'),(4,'101','TRONG','DA_DAT','LE_TAN','Đặt phòng DP616A41','2026-12-08 17:50:16'),(5,'101','DA_DAT','TRONG','LE_TAN','Hủy phiếu DP616A41','2026-12-08 17:50:47'),(6,'201','DA_DAT','TRONG','LE_TAN',NULL,'2026-12-08 17:55:05'),(7,'201','TRONG','BAO_TRI','LE_TAN','11111','2026-12-08 17:59:02'),(8,'201','BAO_TRI','TRONG','LE_TAN',NULL,'2026-12-08 17:59:06'),(9,'202','DA_DAT','TRONG','LE_TAN',NULL,'2026-12-08 17:59:18'),(10,'101','TRONG','DA_DAT','LE_TAN','Đặt phòng DPAF1652','2026-12-08 17:59:57'),(11,'101','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT140326','2026-12-08 18:00:12'),(12,'101','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HD5CCF29','2026-12-08 18:00:19'),(13,'201','TRONG','DA_DAT','LE_TAN','Đặt phòng DP0B3C78','2026-12-08 18:03:34'),(14,'201','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTE8435C','2026-12-08 18:04:01'),(15,'301','DA_DAT','TRONG','LE_TAN',NULL,'2026-12-08 18:04:41'),(16,'301','TRONG','DA_DAT','LE_TAN','Đặt phòng DP54EA53','2026-12-08 18:04:54'),(17,'301','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT2B7DA8','2026-12-08 18:05:05'),(18,'101','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-08 18:09:18'),(19,'101','TRONG','BAO_TRI','LE_TAN','kkkkk\'','2026-12-08 18:17:51'),(20,'101','BAO_TRI','TRONG','LE_TAN',NULL,'2026-12-08 18:18:13'),(21,'101','TRONG','DA_DAT','LE_TAN','Đặt phòng DPDD1DAA','2026-12-08 18:18:57'),(22,'101','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTA58FF3','2026-12-08 18:19:06'),(23,'202','TRONG','DA_DAT','LE_TAN','Đặt phòng DPF33E41','2026-12-08 18:26:12'),(24,'202','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTC55913','2026-12-08 18:26:30'),(25,'202','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HD655315','2026-12-08 18:27:07'),(26,'101','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDC9F8CF','2026-12-08 18:28:25'),(27,'201','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HD5E4E20','2026-12-08 18:29:03'),(28,'101','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-08 18:29:14'),(29,'102','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-08 18:29:18'),(30,'201','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-08 18:29:21'),(31,'202','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-08 18:29:23'),(32,'301','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Đổi sang 201: jjj','2026-12-08 18:29:49'),(33,'201','TRONG','DANG_SU_DUNG','LE_TAN','Đổi từ 301: jjj','2026-12-08 18:29:49'),(34,'301','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-08 18:30:01'),(35,'201','TRONG','DA_DAT','LE_TAN','Đặt phòng DP3D2FFF','2026-12-08 18:36:40'),(36,'202','TRONG','DA_DAT','LE_TAN','Đặt phòng DPE33AAD','2026-12-08 18:36:50'),(37,'202','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTFFA6CD','2026-12-08 18:37:01'),(38,'201','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT68FAAC','2026-12-08 18:37:07'),(39,'201','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Đổi sang 301: kkk','2026-12-08 18:37:52'),(40,'301','TRONG','DANG_SU_DUNG','LE_TAN','Đổi từ 201: kkk','2026-12-08 18:37:52'),(41,'101','TRONG','DA_DAT','LE_TAN','Đặt phòng DP2C238E','2026-12-08 18:49:30'),(42,'101','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT01F4B7','2026-12-08 18:49:36'),(43,'102','TRONG','DA_DAT','LE_TAN','Đặt phòng DP018AE1','2026-12-08 18:52:30'),(44,'102','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT4914D3','2026-12-08 18:52:55'),(45,'102','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HD95815F','2026-12-08 18:55:18'),(46,'101','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HD79619F','2026-12-08 18:55:27'),(47,'301','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HD3CF305','2026-12-08 18:55:32'),(48,'202','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDC0E18B','2026-12-08 18:55:37'),(49,'101','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-08 18:55:43'),(50,'201','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-08 18:55:48'),(51,'201','TRONG','DA_DAT','LE_TAN','Đặt phòng DP8E6DD9','2026-12-08 18:56:01'),(52,'201','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTA9D5E3','2026-12-08 18:56:13'),(53,'101','TRONG','DA_DAT','LE_TAN','Đặt phòng DP2EDFB4','2026-12-09 08:41:30'),(54,'101','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT41C8B2','2026-12-09 08:41:57'),(55,'101','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HD3FF471','2026-12-09 08:42:02'),(56,'101','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-09 08:49:03'),(57,'102','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-09 08:49:05'),(58,'202','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-09 08:49:08'),(59,'301','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-09 08:49:11'),(60,'101','TRONG','DA_DAT','LE_TAN','Đặt phòng DP370696','2026-12-09 09:09:44'),(61,'102','TRONG','DA_DAT','LE_TAN','Đặt phòng DP370696','2026-12-09 09:09:44'),(62,'101','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT780C75','2026-12-09 09:09:54'),(63,'102','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT780C75','2026-12-09 09:09:54'),(64,'101','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDDC1B29','2026-12-09 09:22:08'),(65,'102','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDDC1B29','2026-12-09 09:22:08'),(66,'101','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-09 09:22:24'),(67,'409','TRONG','DA_DAT','LE_TAN','Đặt phòng DP23D9B7','2026-12-09 09:43:26'),(68,'409','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTE8E4CE','2026-12-09 17:46:53'),(69,'409','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HD83A9E0','2026-12-09 17:53:58'),(70,'409','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-09 17:56:43'),(71,'204','TRONG','DA_DAT','LE_TAN','Đặt phòng DP1A876A','2026-12-09 18:00:44'),(72,'204','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT9EBFE6','2026-12-09 18:00:51'),(73,'201','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDBC83F8','2026-12-09 18:01:20'),(74,'204','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HD436AC1','2026-12-09 18:01:56'),(75,'102','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-09 18:02:34'),(76,'201','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-09 18:02:36'),(77,'204','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-09 18:02:39'),(78,'101','TRONG','DA_DAT','LE_TAN','Đặt phòng DP9F1DE9','2026-12-09 18:03:00'),(79,'102','TRONG','DA_DAT','LE_TAN','Đặt phòng DP9F1DE9','2026-12-09 18:03:00'),(80,'301','TRONG','DA_DAT','LE_TAN','Đặt phòng DP9F1DE9','2026-12-09 18:03:00'),(81,'201','TRONG','DA_DAT','LE_TAN','Đặt phòng DP9F1DE9','2026-12-09 18:03:00'),(82,'302','TRONG','DA_DAT','LE_TAN','Đặt phòng DP9F1DE9','2026-12-09 18:03:00'),(83,'310','TRONG','DA_DAT','LE_TAN','Đặt phòng DP9F1DE9','2026-12-09 18:03:00'),(84,'210','TRONG','DA_DAT','LE_TAN','Đặt phòng DP9F1DE9','2026-12-09 18:03:00'),(85,'101','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTBE345C','2026-12-09 18:03:21'),(86,'102','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTBE345C','2026-12-09 18:03:21'),(87,'301','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTBE345C','2026-12-09 18:03:21'),(88,'201','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTBE345C','2026-12-09 18:03:21'),(89,'302','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTBE345C','2026-12-09 18:03:21'),(90,'310','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTBE345C','2026-12-09 18:03:21'),(91,'210','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTBE345C','2026-12-09 18:03:21'),(92,'101','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HD5D6C0B','2026-12-09 18:03:41'),(93,'102','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HD5D6C0B','2026-12-09 18:03:41'),(94,'301','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HD5D6C0B','2026-12-09 18:03:41'),(95,'201','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HD5D6C0B','2026-12-09 18:03:41'),(96,'302','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HD5D6C0B','2026-12-09 18:03:41'),(97,'310','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HD5D6C0B','2026-12-09 18:03:41'),(98,'210','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HD5D6C0B','2026-12-09 18:03:41'),(99,'101','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-11 06:26:30'),(100,'102','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-11 06:26:33'),(101,'201','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-11 06:26:36'),(102,'210','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-11 06:26:40'),(103,'301','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-11 06:26:42'),(104,'310','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-11 06:26:54'),(105,'404','TRONG','DA_DAT','LE_TAN','Đặt phòng DPC91085','2026-12-11 06:27:32'),(106,'404','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT67CB6D','2026-12-11 06:27:45'),(107,'404','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDD29CDB','2026-12-11 06:27:53'),(108,'102','TRONG','DA_DAT','LE_TAN','Đặt phòng DPB89194','2026-12-11 06:28:20'),(109,'102','DA_DAT','TRONG','LE_TAN','Hủy phiếu DPB89194','2026-12-11 06:48:39'),(110,'105','TRONG','DA_DAT','LE_TAN','Đặt phòng DP2CDC1E','2026-12-11 06:57:25'),(111,'105','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTF04354','2026-12-11 07:02:07'),(112,'105','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDFAD772','2026-12-11 07:05:48'),(113,'104','TRONG','DA_DAT','LE_TAN','Đặt phòng DPC74A5E','2026-12-11 07:08:07'),(114,'104','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT1CBEA9','2026-12-11 07:08:15'),(115,'104','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDA35082','2026-12-11 07:08:56'),(116,'102','TRONG','DA_DAT','LE_TAN','Đặt phòng DP508C7F','2026-12-11 07:10:53'),(117,'102','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT643194','2026-12-11 07:11:00'),(118,'102','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDD907A6','2026-12-11 07:12:33'),(119,'408','TRONG','DA_DAT','LE_TAN','Đặt phòng DPB09F73','2026-12-11 07:19:36'),(120,'408','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTBC2617','2026-12-11 07:19:52'),(121,'408','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HD261141','2026-12-11 07:21:46'),(122,'107','TRONG','DA_DAT','LE_TAN','Đặt phòng DPD9B9AC','2026-12-11 07:32:52'),(123,'107','DA_DAT','TRONG','LE_TAN','Hủy phiếu DPD9B9AC','2026-12-11 07:33:11'),(124,'101','TRONG','DA_DAT','LE_TAN','Đặt phòng DP6D8B0A','2026-12-11 07:37:21'),(125,'101','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT656D70','2026-12-11 07:37:41'),(126,'101','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HD7C1BF5','2026-12-11 07:37:59'),(127,'108','TRONG','DA_DAT','LE_TAN','Đặt phòng DP1DCABD','2026-12-11 07:39:53'),(128,'108','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT45B55B','2026-12-11 07:40:06'),(129,'108','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HD27EC78','2026-12-11 07:40:13'),(130,'107','TRONG','DA_DAT','LE_TAN','Đặt phòng DPFEC830','2026-12-11 07:43:11'),(131,'206','TRONG','DA_DAT','LE_TAN','Đặt phòng DPE681F0','2026-12-11 07:43:38'),(132,'206','DA_DAT','TRONG','LE_TAN','Hủy phiếu DPE681F0','2026-12-11 07:43:49'),(133,'107','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT07F51E','2026-12-11 07:44:16'),(134,'107','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDA160B7','2026-12-11 07:44:31'),(135,'109','TRONG','DA_DAT','LE_TAN','Đặt phòng DP67B7B2','2026-12-11 07:45:08'),(136,'109','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT3E997C','2026-12-11 07:45:17'),(137,'101','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-11 10:45:28'),(138,'102','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-11 10:45:33'),(139,'104','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-11 10:45:37'),(140,'102','TRONG','DA_DAT','LE_TAN','Đặt phòng DP2173D5','2026-12-11 10:46:54'),(141,'102','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT24FE2B','2026-12-11 10:47:07'),(142,'102','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDA46EA9','2026-12-11 10:47:39'),(143,'109','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HD4FA923','2026-12-11 10:47:47'),(144,'101','TRONG','DA_DAT','LE_TAN','Đặt phòng DP239FA9','2026-12-11 10:47:59'),(145,'101','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTDBBECB','2026-12-11 10:48:11'),(146,'101','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HD91DA2A','2026-12-11 10:48:27'),(147,'104','TRONG','DA_DAT','LE_TAN','Đặt phòng DP1F2A45','2026-12-11 11:00:04'),(148,'104','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT98672A','2026-12-11 11:00:18'),(149,'110','TRONG','DA_DAT','LE_TAN','Đặt phòng DP9299B9','2026-12-11 11:00:44'),(150,'110','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTAB0174','2026-12-11 11:00:50'),(151,'202','TRONG','DA_DAT','LE_TAN','Đặt phòng DPE71D7B','2026-12-11 11:07:21'),(152,'207','TRONG','DA_DAT','LE_TAN','Đặt phòng DPE71D7B','2026-12-11 11:07:21'),(153,'206','TRONG','DA_DAT','LE_TAN','Đặt phòng DPE71D7B','2026-12-11 11:07:21'),(154,'202','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT37520A','2026-12-11 11:07:33'),(155,'207','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT37520A','2026-12-11 11:07:33'),(156,'206','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT37520A','2026-12-11 11:07:33'),(157,'204','TRONG','DA_DAT','LE_TAN','Đặt phòng DP5ADFD9','2026-12-11 11:08:22'),(158,'205','TRONG','DA_DAT','LE_TAN','Đặt phòng DP5ADFD9','2026-12-11 11:08:22'),(159,'204','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT25523C','2026-12-11 11:08:31'),(160,'205','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT25523C','2026-12-11 11:08:31'),(161,'204','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDDV92E4','2026-12-11 11:08:42'),(162,'205','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDDV92E4','2026-12-11 11:08:42'),(163,'202','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDDVB18B','2026-12-11 11:08:52'),(164,'207','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDDVB18B','2026-12-11 11:08:52'),(165,'206','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDDVB18B','2026-12-11 11:08:52'),(166,'110','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDDV251B','2026-12-11 11:08:57'),(167,'104','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDDV31DE','2026-12-11 11:09:02'),(168,'305','TRONG','DA_DAT','LE_TAN','Đặt phòng DP7CAF52','2026-12-11 11:09:21'),(169,'401','TRONG','DA_DAT','LE_TAN','Đặt phòng DP7CAF52','2026-12-11 11:09:21'),(170,'305','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTDD704D','2026-12-11 11:09:32'),(171,'401','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTDD704D','2026-12-11 11:09:32'),(172,'305','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDDVDD22','2026-12-11 11:10:02'),(173,'401','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDDVDD22','2026-12-11 11:10:02'),(174,'301','TRONG','DA_DAT','LE_TAN','Đặt phòng DP835B4C','2026-12-11 11:10:36'),(175,'307','TRONG','DA_DAT','LE_TAN','Đặt phòng DP835B4C','2026-12-11 11:10:36'),(176,'301','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT24D31B','2026-12-11 11:10:48'),(177,'307','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT24D31B','2026-12-11 11:10:48'),(178,'301','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDDVB2C6','2026-12-11 11:11:36'),(179,'307','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDDVB2C6','2026-12-11 11:11:36'),(180,'106','TRONG','DA_DAT','LE_TAN','Đặt phòng DPC3DDAC','2026-12-11 11:15:15'),(181,'406','TRONG','DA_DAT','LE_TAN','Đặt phòng DPC3DDAC','2026-12-11 11:15:15'),(182,'409','TRONG','DA_DAT','LE_TAN','Đặt phòng DPC3DDAC','2026-12-11 11:15:15'),(183,'208','TRONG','DA_DAT','LE_TAN','Đặt phòng DPC3DDAC','2026-12-11 11:15:15'),(184,'209','TRONG','DA_DAT','LE_TAN','Đặt phòng DPC3DDAC','2026-12-11 11:15:15'),(185,'210','TRONG','DA_DAT','LE_TAN','Đặt phòng DP87CF4F','2026-12-11 11:19:10'),(186,'303','TRONG','DA_DAT','LE_TAN','Đặt phòng DP87CF4F','2026-12-11 11:19:10'),(187,'106','DA_DAT','TRONG','LE_TAN','Hủy phiếu DPC3DDAC','2026-12-11 11:19:41'),(188,'406','DA_DAT','TRONG','LE_TAN','Hủy phiếu DPC3DDAC','2026-12-11 11:19:41'),(189,'409','DA_DAT','TRONG','LE_TAN','Hủy phiếu DPC3DDAC','2026-12-11 11:19:41'),(190,'208','DA_DAT','TRONG','LE_TAN','Hủy phiếu DPC3DDAC','2026-12-11 11:19:41'),(191,'209','DA_DAT','TRONG','LE_TAN','Hủy phiếu DPC3DDAC','2026-12-11 11:19:41'),(192,'210','DA_DAT','TRONG','LE_TAN','Hủy phiếu DP87CF4F','2026-12-11 11:19:58'),(193,'303','DA_DAT','TRONG','LE_TAN','Hủy phiếu DP87CF4F','2026-12-11 11:19:58'),(194,'101','DANG_DON_DEP','TRONG','QUAN_LY',NULL,'2026-12-11 12:16:25'),(195,'102','DANG_DON_DEP','TRONG','QUAN_LY',NULL,'2026-12-11 12:16:28'),(196,'104','DANG_DON_DEP','TRONG','QUAN_LY',NULL,'2026-12-11 12:16:30'),(197,'105','DANG_DON_DEP','TRONG','QUAN_LY',NULL,'2026-12-11 12:16:33'),(198,'107','DANG_DON_DEP','TRONG','QUAN_LY',NULL,'2026-12-11 12:16:35'),(199,'108','DANG_DON_DEP','TRONG','QUAN_LY',NULL,'2026-12-11 12:16:37'),(200,'109','DANG_DON_DEP','TRONG','QUAN_LY',NULL,'2026-12-11 12:16:39'),(201,'110','DANG_DON_DEP','TRONG','QUAN_LY',NULL,'2026-12-11 12:16:41'),(202,'204','DANG_DON_DEP','TRONG','QUAN_LY',NULL,'2026-12-11 12:16:44'),(203,'202','DANG_DON_DEP','TRONG','QUAN_LY',NULL,'2026-12-11 12:16:47'),(204,'205','DANG_DON_DEP','TRONG','QUAN_LY',NULL,'2026-12-11 12:16:49'),(205,'206','DANG_DON_DEP','TRONG','QUAN_LY',NULL,'2026-12-11 12:16:51'),(206,'207','DANG_DON_DEP','TRONG','QUAN_LY',NULL,'2026-12-11 12:16:53'),(207,'301','DANG_DON_DEP','TRONG','QUAN_LY',NULL,'2026-12-11 12:16:56'),(208,'305','DANG_DON_DEP','TRONG','QUAN_LY',NULL,'2026-12-11 12:17:00'),(209,'302','DANG_DON_DEP','TRONG','QUAN_LY',NULL,'2026-12-11 12:17:02'),(210,'307','DANG_DON_DEP','TRONG','QUAN_LY',NULL,'2026-12-11 12:17:04'),(211,'401','DANG_DON_DEP','TRONG','QUAN_LY',NULL,'2026-12-11 12:17:07'),(212,'404','DANG_DON_DEP','TRONG','QUAN_LY',NULL,'2026-12-11 12:17:09'),(213,'408','DANG_DON_DEP','TRONG','QUAN_LY',NULL,'2026-12-11 12:17:12'),(214,'104','TRONG','DA_DAT','LE_TAN','Đặt phòng DPB74431','2026-12-12 10:18:49'),(215,'104','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTF4A05B','2026-12-12 10:19:17'),(216,'102','TRONG','DA_DAT','LE_TAN','Đặt phòng DP1093D8','2026-12-12 12:49:41'),(217,'101','TRONG','DA_DAT','LE_TAN','Đặt phòng DP1FBCCB','2026-12-12 12:53:37'),(218,'101','DA_DAT','TRONG','LE_TAN',NULL,'2026-12-12 12:54:09'),(219,'101','TRONG','DA_DAT','LE_TAN','Đặt phòng DPD67E1F','2026-12-12 13:01:31'),(220,'101','DA_DAT','TRONG','LE_TAN','Khách không đến DPD67E1F','2026-12-12 13:07:38'),(221,'102','DA_DAT','TRONG','LE_TAN','Khách không đến DP1093D8','2026-12-12 13:07:38'),(222,'101','TRONG','DA_DAT','LE_TAN','Đặt phòng DP0EFAA4','2026-12-12 13:30:52'),(223,'101','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTCDE85B','2026-12-12 13:31:34'),(224,'101','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDDV6741','2026-12-12 13:33:40'),(225,'101','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-12 13:42:09'),(226,'101','TRONG','DA_DAT','LE_TAN','Đặt phòng DP2903E7','2026-12-12 13:42:22'),(227,'101','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT53A4BB','2026-12-12 13:42:36'),(228,'101','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDDV982D','2026-12-12 13:42:40'),(229,'101','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-12 13:44:17'),(230,'102','TRONG','DA_DAT','LE_TAN','Đặt phòng DP8BE4E8','2026-12-17 13:56:52'),(231,'102','DA_DAT','TRONG','LE_TAN','Hủy phiếu DP8BE4E8','2026-12-17 13:57:39'),(232,'101','TRONG','DA_DAT','LE_TAN','Đặt phòng DP9E5638','2026-12-17 14:03:04'),(233,'102','TRONG','DA_DAT','LE_TAN','Đặt phòng DP9E5638','2026-12-17 14:03:04'),(234,'101','DA_DAT','TRONG','LE_TAN','Khách không đến DP9E5638','2026-12-17 14:03:21'),(235,'102','DA_DAT','TRONG','LE_TAN','Khách không đến DP9E5638','2026-12-17 14:03:21'),(236,'102','TRONG','DA_DAT','LE_TAN','Đặt phòng DP39A58B','2026-12-17 14:05:57'),(237,'102','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LTA5B929','2026-12-17 14:08:42'),(238,'101','TRONG','DA_DAT','LE_TAN','Đặt phòng DP1A802A','2026-12-17 14:10:30'),(239,'101','DA_DAT','TRONG','LE_TAN','Hủy phiếu DP1A802A','2026-12-17 14:10:48'),(240,'101','TRONG','DA_DAT','LE_TAN','Đặt phòng DP1DB92A','2026-12-17 14:17:49'),(241,'101','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT29A9F0','2026-12-17 14:17:58'),(242,'101','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDDVF33F','2026-12-17 14:43:45'),(243,'101','DANG_DON_DEP','TRONG','LE_TAN',NULL,'2026-12-17 14:44:24'),(244,'102','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Đổi sang 101: deo thich','2026-12-17 14:58:09'),(245,'101','TRONG','DANG_SU_DUNG','LE_TAN','Đổi từ 102: deo thich','2026-12-17 14:58:09'),(246,'104','DANG_SU_DUNG','DANG_DON_DEP','LE_TAN','Check-out HDDV1DCC','2026-12-17 15:00:36'),(247,'105','TRONG','DA_DAT','LE_TAN','Đặt phòng DP741892','2026-12-17 15:01:19'),(248,'105','DA_DAT','DANG_SU_DUNG','LE_TAN','Check-in LT8FF68B','2026-12-17 15:01:39');
/*!40000 ALTER TABLE `nhat_ky_phong` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `phieu_dat_phong`
--

DROP TABLE IF EXISTS `phieu_dat_phong`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `phieu_dat_phong` (
  `ma_phieu` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ma_kh` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ma_nv_lap` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ngay_lap` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `ngay_nhan` date NOT NULL,
  `ngay_tra` date NOT NULL,
  `kenh_dat` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `trang_thai` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `han_giu_phong` datetime DEFAULT NULL,
  `yeu_cau_dac_biet` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `la_phieu_doan` tinyint(1) NOT NULL DEFAULT '0',
  `ten_doan` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `so_thanh_vien` int DEFAULT '0',
  `gop_hoa_don` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`ma_phieu`),
  KEY `ma_kh` (`ma_kh`),
  KEY `ma_nv_lap` (`ma_nv_lap`),
  CONSTRAINT `phieu_dat_phong_ibfk_1` FOREIGN KEY (`ma_kh`) REFERENCES `khach_hang` (`ma_kh`),
  CONSTRAINT `phieu_dat_phong_ibfk_2` FOREIGN KEY (`ma_nv_lap`) REFERENCES `nhan_vien` (`ma_nv`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `phieu_dat_phong`
--

LOCK TABLES `phieu_dat_phong` WRITE;
/*!40000 ALTER TABLE `phieu_dat_phong` DISABLE KEYS */;
INSERT INTO `phieu_dat_phong` VALUES ('DP018AE1','KH01','NV03','2026-12-09 01:52:30','2026-12-09','2026-12-11','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP0B3C78','KH01','NV03','2026-12-09 01:03:34','2026-12-09','2026-12-11','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP0EFAA4','KH01','NV03','2026-12-12 20:30:53','2026-12-12','2026-12-14','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP1093D8','KHCB90BB','NV03','2026-12-12 19:49:41','2026-12-12','2026-12-14','TRUC_TIEP','KHONG_DEN',NULL,'',0,NULL,0,1),('DP1A802A','KH01','NV03','2026-12-17 21:10:31','2026-12-17','2026-12-19','DIEN_THOAI','DA_HUY',NULL,'',0,NULL,0,1),('DP1A876A','KH01','NV03','2026-12-10 01:00:45','2026-12-10','2026-12-12','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP1DB92A','KH01','NV03','2026-12-17 21:17:50','2026-12-17','2026-12-19','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP1DCABD','KH01','NV03','2026-12-11 14:39:53','2026-12-11','2026-12-13','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP1F2A45','KH01','NV03','2026-12-11 18:00:05','2026-12-11','2026-12-13','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP1FBCCB','KH01','NV03','2026-12-12 19:53:38','2026-12-16','2026-12-18','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP2173D5','KH7839C0','NV03','2026-12-11 17:46:55','2026-12-11','2026-12-13','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP239FA9','KH7839C0','NV03','2026-12-11 17:48:00','2026-12-11','2026-12-13','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP23D9B7','KH01','NV03','2026-12-09 16:43:26','2026-12-09','2026-12-11','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP240BFF','KH01','NV03','2026-12-09 00:21:30','2026-12-09','2026-12-11','TRUC_TIEP','DA_HUY',NULL,'',0,NULL,0,1),('DP2903E7','KH01','NV03','2026-12-12 20:42:23','2026-12-12','2026-12-14','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP2C238E','KH01','NV03','2026-12-09 01:49:31','2026-12-09','2026-12-11','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP2CDC1E','KH052EF2','NV03','2026-12-11 13:57:26','2026-12-11','2026-12-13','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP2EDFB4','KH01','NV03','2026-12-09 15:41:30','2026-12-09','2026-12-11','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP321FC1','KH01','NV03','2026-12-12 20:31:23','2026-12-14','2026-12-16','TRUC_TIEP','KHONG_DEN',NULL,'',0,NULL,0,1),('DP370696','KH01','NV03','2026-12-09 16:09:44','2026-12-09','2026-12-11','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP39A58B','KH01','NV03','2026-12-17 21:05:57','2026-12-17','2026-12-20','DIEN_THOAI','DA_HUY',NULL,'',0,NULL,0,1),('DP3D2FFF','KH01','NV03','2026-12-09 01:36:40','2026-12-09','2026-12-11','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP3FF18C','KH01','NV03','2026-12-09 00:42:09','2026-12-09','2026-12-11','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP508C7F','KHB01220','NV03','2026-12-11 14:10:54','2026-12-11','2026-12-13','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP533D07','KH7839C0','NV03','2026-12-09 01:08:40','2026-12-09','2026-12-11','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP54EA53','KH01','NV03','2026-12-09 01:04:55','2026-12-09','2026-12-11','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP5ADFD9','KH01','NV03','2026-12-11 18:08:23','2026-12-11','2026-12-13','DIEN_THOAI','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP5B1547','KH01','NV03','2026-12-12 20:09:59','2026-12-14','2026-12-16','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP5E9D13','KH01','NV03','2026-12-17 22:03:40','2026-12-20','2026-12-21','TRUC_TIEP','DA_XAC_NHAN',NULL,'',0,NULL,0,1),('DP616A41','KH01','NV03','2026-12-09 00:50:16','2026-12-09','2026-12-11','TRUC_TIEP','DA_HUY',NULL,'',0,NULL,0,1),('DP67B7B2','KH01','NV03','2026-12-11 14:45:09','2026-12-11','2026-12-13','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP6D8B0A','KH01','NV03','2026-12-11 14:37:22','2026-12-11','2026-12-13','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP741892','KH01','NV03','2026-12-17 22:01:19','2026-12-17','2026-12-19','TRUC_TIEP','DA_NHAN_PHONG',NULL,'',0,NULL,0,1),('DP7CAF52','KH01','NV03','2026-12-11 18:09:22','2026-12-11','2026-12-13','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP835B4C','KH01','NV03','2026-12-11 18:10:36','2026-12-11','2026-12-13','DIEN_THOAI','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP87CF4F','KH01','NV03','2026-12-11 18:19:10','2026-12-11','2026-12-13','DIEN_THOAI','DA_HUY',NULL,'',0,NULL,0,1),('DP8BE4E8','KH01','NV03','2026-12-17 20:56:52','2026-12-17','2026-12-19','DIEN_THOAI','DA_HUY',NULL,'',0,NULL,0,1),('DP8E6DD9','KH01','NV03','2026-12-09 01:56:01','2026-12-09','2026-12-11','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP9299B9','KH01','NV03','2026-12-11 18:00:44','2026-12-11','2026-12-13','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DP9E5638','KHBA2EE3','NV03','2026-12-17 21:03:04','2026-12-17','2026-12-19','DIEN_THOAI','KHONG_DEN',NULL,'',0,NULL,0,1),('DP9F1DE9','KH01','NV03','2026-12-10 01:03:00','2026-12-10','2026-12-12','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DPAF1652','KH01','NV03','2026-12-09 00:59:58','2026-12-09','2026-12-11','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DPB09F73','KH38E982','NV03','2026-12-11 14:19:36','2026-12-11','2026-12-13','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DPB74431','KH01','NV03','2026-12-12 17:18:49','2026-12-13','2026-12-14','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DPB89194','KH01','NV03','2026-12-11 13:28:20','2026-12-11','2026-12-13','TRUC_TIEP','DA_HUY',NULL,'',0,NULL,0,1),('DPBAE1A9','KH01','NV03','2026-12-12 20:02:23','2026-12-20','2026-12-22','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DPC3DDAC','KH01','NV03','2026-12-11 18:15:16','2026-12-11','2026-12-13','DIEN_THOAI','DA_HUY',NULL,'',1,'',0,1),('DPC74A5E','KH1DCD41','NV03','2026-12-11 14:08:08','2026-12-11','2026-12-13','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DPC91085','KH01','NV03','2026-12-11 13:27:32','2026-12-11','2026-12-13','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DPD67E1F','KH01','NV03','2026-12-12 20:01:32','2026-12-12','2026-12-14','TRUC_TIEP','KHONG_DEN',NULL,'',0,NULL,0,1),('DPD9B9AC','KHBD583F','NV03','2026-12-11 14:32:52','2026-12-11','2026-12-13','TRUC_TIEP','DA_HUY',NULL,'',0,NULL,0,1),('DPDA7988','KH01','NV03','2026-12-09 00:42:46','2026-12-09','2026-12-11','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DPDD1DAA','KH01','NV03','2026-12-09 01:18:58','2026-12-09','2026-12-11','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DPE33AAD','KH01','NV03','2026-12-09 01:36:50','2026-12-09','2026-12-11','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DPE681F0','KH01','NV03','2026-12-11 14:43:39','2026-12-11','2026-12-13','TRUC_TIEP','DA_HUY',NULL,'',0,NULL,0,1),('DPE71D7B','KH01','NV03','2026-12-11 18:07:21','2026-12-11','2026-12-13','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DPF20676','KH01','NV03','2026-12-12 20:09:21','2026-12-14','2026-12-16','TRUC_TIEP','KHONG_DEN',NULL,'',0,NULL,0,1),('DPF33E41','KH7522ED','NV03','2026-12-09 01:26:12','2026-12-09','2026-12-11','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DPF3AC53','KH01','NV03','2026-12-17 21:16:37','2026-12-19','2026-12-20','TRUC_TIEP','DA_XAC_NHAN',NULL,'',0,NULL,0,1),('DPF477F5','KH01','NV03','2026-12-09 00:21:48','2026-12-09','2026-12-11','TRUC_TIEP','DA_HUY',NULL,'',0,NULL,0,1),('DPFB0DB9','KH01','NV03','2026-12-09 00:41:24','2026-12-09','2026-12-11','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1),('DPFEC830','KH01','NV03','2026-12-11 14:43:11','2026-12-11','2026-12-13','TRUC_TIEP','DA_HOAN_THANH',NULL,'',0,NULL,0,1);
/*!40000 ALTER TABLE `phieu_dat_phong` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `phong`
--

DROP TABLE IF EXISTS `phong`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `phong` (
  `so_phong` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `tang` int NOT NULL,
  `ma_loai` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `trang_thai` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'TRONG',
  `dien_tich` double DEFAULT '25',
  `huong` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `tam_nhin` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ghi_chu` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ngung_su_dung` tinyint(1) NOT NULL DEFAULT '0',
  `loai_giuong` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Giường đôi',
  PRIMARY KEY (`so_phong`),
  KEY `ma_loai` (`ma_loai`),
  CONSTRAINT `phong_ibfk_1` FOREIGN KEY (`ma_loai`) REFERENCES `loai_phong` (`ma`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `phong`
--

LOCK TABLES `phong` WRITE;
/*!40000 ALTER TABLE `phong` DISABLE KEYS */;
INSERT INTO `phong` VALUES ('101',1,'STD','DANG_SU_DUNG',22,'Đông','Sân vườn',NULL,0,'Giường đôi'),('102',1,'STD','DANG_DON_DEP',22,'Tây','Phố',NULL,0,'Giường đôi'),('103',1,'SUP','BAO_TRI',26,'Nam','Hồ bơi',NULL,0,'Giường đôi'),('104',1,'STD','DANG_DON_DEP',22,'Bắc','Phố',NULL,0,'Giường đôi'),('105',1,'STD','DANG_SU_DUNG',22,'Đông','Sân vườn',NULL,0,'Giường đơn'),('106',1,'SUP','TRONG',26,'Tây','Phố',NULL,0,'Giường đôi'),('107',1,'SUP','TRONG',26,'Nam','Hồ bơi',NULL,0,'2 Giường đơn'),('108',1,'SUP','TRONG',26,'Bắc','Phố',NULL,0,'Giường đôi'),('109',1,'SUP','TRONG',26,'Đông','Hồ bơi',NULL,0,'Giường đơn'),('110',1,'SUP','TRONG',26,'Tây','Sân vườn',NULL,0,'2 Giường đơn'),('201',2,'DLX','TRONG',32,'Đông','Biển',NULL,0,'Giường đôi'),('202',2,'DLX','TRONG',32,'Đông','Biển',NULL,0,'Giường đôi'),('203',2,'SUP','BAO_TRI',26,'Nam','Biển',NULL,0,'2 Giường đơn'),('204',2,'SUP','TRONG',26,'Bắc','Phố',NULL,0,'Giường đôi'),('205',2,'SUP','TRONG',26,'Đông','Hồ bơi',NULL,0,'Giường đơn'),('206',2,'DLX','TRONG',32,'Tây','Phố',NULL,0,'Giường đôi lớn'),('207',2,'DLX','TRONG',32,'Nam','Biển',NULL,0,'2 Giường đơn'),('208',2,'DLX','TRONG',32,'Bắc','Thành phố',NULL,0,'Giường đôi lớn'),('209',2,'DLX','TRONG',32,'Đông','Biển',NULL,0,'Giường đôi lớn'),('210',2,'DLX','TRONG',32,'Tây','Biển',NULL,0,'2 Giường đơn'),('301',3,'SUT','TRONG',50,'Đông Nam','Toàn cảnh',NULL,0,'Giường đôi'),('302',3,'SUP','TRONG',26,'Tây','Phố',NULL,0,'2 Giường đơn'),('303',3,'DLX','TRONG',32,'Nam','Biển',NULL,0,'Giường đôi lớn'),('304',3,'DLX','TRONG',32,'Bắc','Thành phố',NULL,0,'2 Giường đơn'),('305',3,'DLX','TRONG',34,'Đông','Biển',NULL,0,'Giường đôi lớn'),('306',3,'DLX','TRONG',34,'Tây','Biển',NULL,0,'2 Giường đơn'),('307',3,'SUT','TRONG',48,'Nam','Toàn cảnh',NULL,0,'Giường đôi lớn'),('308',3,'SUT','TRONG',48,'Bắc','Toàn cảnh',NULL,0,'Giường đôi lớn'),('309',3,'SUT','TRONG',50,'Đông Nam','Toàn cảnh',NULL,0,'Giường đôi lớn'),('310',3,'SUT','TRONG',50,'Đông','Biển',NULL,0,'Giường đôi lớn'),('401',4,'DLX','TRONG',34,'Đông','Biển',NULL,0,'Giường đôi lớn'),('402',4,'DLX','TRONG',34,'Tây','Thành phố',NULL,0,'2 Giường đơn'),('403',4,'DLX','TRONG',34,'Nam','Biển',NULL,0,'Giường đôi lớn'),('404',4,'DLX','TRONG',34,'Bắc','Thành phố',NULL,0,'2 Giường đơn'),('405',4,'SUT','TRONG',50,'Đông Nam','Toàn cảnh',NULL,0,'Giường đôi lớn'),('406',4,'SUT','TRONG',50,'Đông','Biển',NULL,0,'Giường đôi lớn'),('407',4,'SUT','TRONG',52,'Nam','Biển',NULL,0,'Giường đôi lớn'),('408',4,'SUT','TRONG',52,'Tây','Toàn cảnh',NULL,0,'Giường đôi lớn'),('409',4,'SUT','TRONG',55,'Đông Nam','Toàn cảnh',NULL,0,'Giường đôi lớn'),('410',4,'SUT','TRONG',55,'Đông','Toàn cảnh',NULL,0,'Giường đôi lớn');
/*!40000 ALTER TABLE `phong` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `su_co_thiet_bi`
--

DROP TABLE IF EXISTS `su_co_thiet_bi`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `su_co_thiet_bi` (
  `id` int NOT NULL AUTO_INCREMENT,
  `ma_kiem_tra` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ten_thiet_bi` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `loai_su_co` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `so_luong` int NOT NULL DEFAULT '1',
  `tien_den_bu` decimal(15,2) NOT NULL DEFAULT '0.00',
  `mien_den_bu` tinyint(1) NOT NULL DEFAULT '0',
  `ly_do` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `ma_kiem_tra` (`ma_kiem_tra`),
  CONSTRAINT `su_co_thiet_bi_ibfk_1` FOREIGN KEY (`ma_kiem_tra`) REFERENCES `kiem_tra_phong` (`ma_kiem_tra`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `su_co_thiet_bi`
--

LOCK TABLES `su_co_thiet_bi` WRITE;
/*!40000 ALTER TABLE `su_co_thiet_bi` DISABLE KEYS */;
/*!40000 ALTER TABLE `su_co_thiet_bi` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `su_dung_dich_vu`
--

DROP TABLE IF EXISTS `su_dung_dich_vu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `su_dung_dich_vu` (
  `id` int NOT NULL AUTO_INCREMENT,
  `ma_luu_tru` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ma_dv` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `so_luong` int NOT NULL,
  `don_gia_tai_thoi_diem` decimal(15,2) NOT NULL,
  `thoi_gian` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `ma_nv_ghi_nhan` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  KEY `ma_luu_tru` (`ma_luu_tru`),
  KEY `ma_dv` (`ma_dv`),
  CONSTRAINT `su_dung_dich_vu_ibfk_1` FOREIGN KEY (`ma_luu_tru`) REFERENCES `luu_tru` (`ma_luu_tru`),
  CONSTRAINT `su_dung_dich_vu_ibfk_2` FOREIGN KEY (`ma_dv`) REFERENCES `dich_vu` (`ma_dv`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `su_dung_dich_vu`
--

LOCK TABLES `su_dung_dich_vu` WRITE;
/*!40000 ALTER TABLE `su_dung_dich_vu` DISABLE KEYS */;
/*!40000 ALTER TABLE `su_dung_dich_vu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `su_dung_vat_tu`
--

DROP TABLE IF EXISTS `su_dung_vat_tu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `su_dung_vat_tu` (
  `id` int NOT NULL AUTO_INCREMENT,
  `ma_luu_tru` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `so_phong` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ma_hang` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ten_hang` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `so_luong` int DEFAULT NULL,
  `don_gia` decimal(15,2) DEFAULT NULL,
  `thanh_tien` decimal(15,2) DEFAULT NULL,
  `nguon` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `thoi_gian` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `su_dung_vat_tu`
--

LOCK TABLES `su_dung_vat_tu` WRITE;
/*!40000 ALTER TABLE `su_dung_vat_tu` DISABLE KEYS */;
INSERT INTO `su_dung_vat_tu` VALUES (1,'LTA5B929','102','HH01','Nước suối Lavie 500ml',1,20000.00,20000.00,'GOI_THEM','2026-12-17 14:46:41'),(2,'LTA5B929','102','HH01','Nước suối Lavie 500ml',3,20000.00,60000.00,'GOI_THEM','2026-12-17 14:47:10'),(3,'','TAT_CA','HH01','Nước suối Lavie 500ml',3,0.00,0.00,'BUONG_PHONG','2026-12-17 14:54:44'),(4,'','TAT_CA','HH03','Bộ bàn chải & kem đánh răng',3,0.00,0.00,'BUONG_PHONG','2026-12-17 14:54:44'),(5,'','TAT_CA','HH05','Bộ dao & kem cạo râu',1,0.00,0.00,'BUONG_PHONG','2026-12-17 14:54:45'),(6,'','TAT_CA','HH01','Nước suối Lavie 500ml',1,0.00,0.00,'BUONG_PHONG','2026-12-17 14:55:10');
/*!40000 ALTER TABLE `su_dung_vat_tu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tai_khoan`
--

DROP TABLE IF EXISTS `tai_khoan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tai_khoan` (
  `ten_dang_nhap` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ma_nv` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `mat_khau_bam` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `vai_tro` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `bi_khoa` tinyint(1) NOT NULL DEFAULT '0',
  `so_lan_sai_lien_tiep` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`ten_dang_nhap`),
  UNIQUE KEY `ma_nv` (`ma_nv`),
  CONSTRAINT `tai_khoan_ibfk_1` FOREIGN KEY (`ma_nv`) REFERENCES `nhan_vien` (`ma_nv`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tai_khoan`
--

LOCK TABLES `tai_khoan` WRITE;
/*!40000 ALTER TABLE `tai_khoan` DISABLE KEYS */;
INSERT INTO `tai_khoan` VALUES ('admin','NV01','8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92','ADMIN',0,0),('buongphong','NV04','8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92','BUONG_PHONG',0,0),('buongphong2','NV05','8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92','BUONG_PHONG',0,0),('letan','NV03','8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92','LE_TAN',0,0),('quanly','NV02','8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92','QUAN_LY',0,0);
/*!40000 ALTER TABLE `tai_khoan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tham_so_he_thong`
--

DROP TABLE IF EXISTS `tham_so_he_thong`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tham_so_he_thong` (
  `khoa` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `gia_tri` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `mo_ta` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`khoa`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tham_so_he_thong`
--

LOCK TABLES `tham_so_he_thong` WRITE;
/*!40000 ALTER TABLE `tham_so_he_thong` DISABLE KEYS */;
INSERT INTO `tham_so_he_thong` VALUES ('GIAM_TOI_DA','0.30','Tổng giảm tối đa 30% (BR-12)'),('GIO_GIU_PHONG','18:00','Giờ giữ phòng mặc định (BR-10)'),('GIO_NHAN_CHUAN','14:00','Giờ nhận phòng chuẩn (BR-11)'),('GIO_TRA_CHUAN','12:00','Giờ trả phòng chuẩn (BR-11)'),('HAN_COC_DIEN_THOAI_GIO','24','Số giờ giữ phòng chờ cọc (BR-06)'),('TY_LE_COC_TOI_THIEU','0.20','Tỷ lệ cọc tối thiểu 20% (BR-06)'),('VAT','0.10','Thuế VAT 10% (BR-12)');
/*!40000 ALTER TABLE `tham_so_he_thong` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `thanh_toan`
--

DROP TABLE IF EXISTS `thanh_toan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `thanh_toan` (
  `id` int NOT NULL AUTO_INCREMENT,
  `ma_hd` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `so_tien` decimal(15,2) NOT NULL,
  `hinh_thuc` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `thoi_gian` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `ma_nv_thu` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  KEY `ma_hd` (`ma_hd`),
  CONSTRAINT `thanh_toan_ibfk_1` FOREIGN KEY (`ma_hd`) REFERENCES `hoa_don` (`ma_hd`)
) ENGINE=InnoDB AUTO_INCREMENT=53 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `thanh_toan`
--

LOCK TABLES `thanh_toan` WRITE;
/*!40000 ALTER TABLE `thanh_toan` DISABLE KEYS */;
INSERT INTO `thanh_toan` VALUES (1,'HDF79709',600000.00,'TIEN_MAT','2026-12-09 00:45:13','NV03'),(2,'HDAC4967',600000.00,'TIEN_MAT','2026-12-09 00:45:30','NV03'),(3,'HD5B2041',600000.00,'TIEN_MAT','2026-12-09 00:45:40','NV03'),(4,'HD5CCF29',600000.00,'TIEN_MAT','2026-12-09 01:00:19','NV03'),(5,'HD6E85CE',600000.00,'TIEN_MAT','2026-12-09 01:18:01','NV03'),(6,'HD655315',600000.00,'TIEN_MAT','2026-12-09 01:27:07','NV03'),(7,'HDC9F8CF',490000.00,'TIEN_MAT','2026-12-09 01:28:25','NV03'),(8,'HD5E4E20',490000.00,'TIEN_MAT','2026-12-09 01:29:03','NV03'),(9,'HDD1C58D',490000.00,'TIEN_MAT','2026-12-09 01:30:34','NV03'),(10,'HD95815F',490000.00,'TIEN_MAT','2026-12-09 01:55:18','NV03'),(11,'HD79619F',490000.00,'TIEN_MAT','2026-12-09 01:55:27','NV03'),(12,'HD3CF305',490000.00,'TIEN_MAT','2026-12-09 01:55:32','NV03'),(13,'HDC0E18B',490000.00,'TIEN_MAT','2026-12-09 01:55:37','NV03'),(14,'HD3FF471',490000.00,'TIEN_MAT','2026-12-09 15:42:02','NV03'),(15,'HDDC1B29',1480000.00,'TIEN_MAT','2026-12-09 16:22:08','NV03'),(16,'HD83A9E0',3064000.00,'TIEN_MAT','2026-12-10 00:53:58','NV03'),(17,'HDBC83F8',490000.00,'TIEN_MAT','2026-12-10 01:01:20','NV03'),(18,'HD436AC1',1024600.00,'TIEN_MAT','2026-12-10 01:01:56','NV03'),(19,'HD5D6C0B',7123000.00,'TIEN_MAT','2026-12-10 01:03:41','NV03'),(20,'HDD29CDB',1876000.00,'TIEN_MAT','2026-12-11 13:27:53','NV03'),(21,'HD9DD5E7',688000.00,'TIEN_MAT','2026-12-11 14:03:01','NV03'),(22,'HDFAD772',688000.00,'TIEN_MAT','2026-12-11 14:05:48','NV03'),(23,'HDA35082',1080000.00,'TIEN_MAT','2026-12-11 14:08:56','NV03'),(24,'HDD907A6',930000.00,'TIEN_MAT','2026-12-11 14:12:33','NV03'),(25,'HD261141',3776800.00,'TIEN_MAT','2026-12-11 14:21:46','NV03'),(26,'HD7C1BF5',688000.00,'TIEN_MAT','2026-12-11 14:37:58','NV03'),(27,'HD27EC78',1163200.00,'TIEN_MAT','2026-12-11 14:40:13','NV03'),(28,'HDA160B7',1163200.00,'TIEN_MAT','2026-12-11 14:44:31','NV03'),(29,'HDE1EF5F',2400000.00,'TIEN_MAT','2026-12-11 14:48:38','NV03'),(30,'HDA46EA9',820000.00,'TIEN_MAT','2026-12-11 17:47:39','NV03'),(31,'HD4FA923',1163200.00,'TIEN_MAT','2026-12-11 17:47:47','NV03'),(32,'HD91DA2A',820000.00,'TIEN_MAT','2026-12-11 17:48:27','NV03'),(33,'HDP7BEDB',2826400.00,'TIEN_MAT','2026-12-11 18:08:31','NV03'),(34,'HDDV92E4',2826400.00,'TIEN_MAT','2026-12-11 18:08:42','NV03'),(35,'HDDVB18B',6232000.00,'TIEN_MAT','2026-12-11 18:08:52','NV03'),(36,'HDDV251B',1070800.00,'TIEN_MAT','2026-12-11 18:08:57','NV03'),(37,'HDDV31DE',622000.00,'TIEN_MAT','2026-12-11 18:09:02','NV03'),(38,'HDP1C3BA',3988000.00,'TIEN_MAT','2026-12-11 18:09:32','NV03'),(39,'HDDVDD22',3988000.00,'TIEN_MAT','2026-12-11 18:10:02','NV03'),(40,'HDPF721E',7578400.00,'TIEN_MAT','2026-12-11 18:10:48','NV03'),(41,'HDDVB2C6',7578400.00,'TIEN_MAT','2026-12-11 18:11:36','NV03'),(42,'HDPA2D9E',561000.00,'TIEN_MAT','2026-12-12 17:19:17','NV03'),(43,'HDP93F97',935000.00,'TIEN_MAT','2026-12-12 19:54:20','NV03'),(44,'HDDVB46E',935000.00,'TIEN_MAT','2026-12-12 20:00:56','NV03'),(45,'HDP14F6C',1028500.00,'TIEN_MAT','2026-12-12 20:08:28','NV03'),(46,'HDPA672B',1870000.00,'TIEN_MAT','2026-12-12 20:11:30','NV03'),(47,'HDP4EFBB',1122000.00,'TIEN_MAT','2026-12-12 20:31:34','NV03'),(48,'HDPD23E9',1122000.00,'TIEN_MAT','2026-12-12 20:42:36','NV03'),(49,'HDP4D793',1028500.00,'TIEN_MAT','2026-12-17 21:17:58','NV03'),(50,'HDDV1DCC',561000.00,'TIEN_MAT','2026-12-17 22:00:36','NV03'),(51,'HDDV8375',935000.00,'TIEN_MAT','2026-12-17 22:00:58','NV03'),(52,'HDPFF003',1028500.00,'TIEN_MAT','2026-12-17 22:01:39','NV03');
/*!40000 ALTER TABLE `thanh_toan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `thiet_bi_phong`
--

DROP TABLE IF EXISTS `thiet_bi_phong`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `thiet_bi_phong` (
  `ma_thiet_bi` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `so_phong` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ten_thiet_bi` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `gia_mua_moi` decimal(15,2) NOT NULL DEFAULT '0.00',
  `ngay_mua` date NOT NULL,
  `tuoi_tho_nam` int NOT NULL DEFAULT '5',
  `tinh_trang` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'BINH_THUONG',
  `so_luong` int NOT NULL DEFAULT '1',
  `so_luong_hu_hong` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`ma_thiet_bi`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `thiet_bi_phong`
--

LOCK TABLES `thiet_bi_phong` WRITE;
/*!40000 ALTER TABLE `thiet_bi_phong` DISABLE KEYS */;
INSERT INTO `thiet_bi_phong` VALUES ('TB101_1','101','Smart TV Samsung 43 inch',10000000.00,'2024-01-01',5,'BINH_THUONG',1,0),('TB101_2','101','Ấm đun siêu tốc',500000.00,'2024-06-01',3,'BINH_THUONG',1,0),('TB102_1','102','Smart TV Samsung 43 inch',10000000.00,'2024-01-01',5,'BINH_THUONG',1,0),('TB201_1','201','Tủ lạnh mini Aqua',4500000.00,'2023-06-01',5,'BINH_THUONG',1,0);
/*!40000 ALTER TABLE `thiet_bi_phong` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-17 23:09:27
