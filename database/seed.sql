-- MySQL dump 10.13  Distrib 26.10.0, for macos26.6 (arm64)
--
-- Host: localhost    Database: slu_finder_local
-- ------------------------------------------------------
-- Server version	9.3.0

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
-- Dumping data for table `tb_roles`
--

LOCK TABLES `tb_roles` WRITE;
/*!40000 ALTER TABLE `tb_roles` DISABLE KEYS */;
INSERT INTO `tb_roles` VALUES ('bd9028dc-e18a-11f1-a033-a2aaf5066fab','STUDENT','SLU Finder Student',NULL,'2026-11-16 06:55:42.727020',NULL,'2026-11-16 06:55:42.727020',NULL,NULL,'ACTIVE');
/*!40000 ALTER TABLE `tb_roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `tb_interests`
--

LOCK TABLES `tb_interests` WRITE;
/*!40000 ALTER TABLE `tb_interests` DISABLE KEYS */;
INSERT INTO `tb_interests` VALUES ('7338502c-e486-11f1-a033-a2aaf5066fab','Music','Entertainment'),('733851e2-e486-11f1-a033-a2aaf5066fab','Gaming','Entertainment'),('73385349-e486-11f1-a033-a2aaf5066fab','Movies','Entertainment'),('73385369-e486-11f1-a033-a2aaf5066fab','Photography','Creative'),('7338538a-e486-11f1-a033-a2aaf5066fab','Art','Creative'),('733853a7-e486-11f1-a033-a2aaf5066fab','Hiking','Outdoor'),('733853c0-e486-11f1-a033-a2aaf5066fab','Travel','Outdoor'),('733853d7-e486-11f1-a033-a2aaf5066fab','Cycling','Sports'),('733853f7-e486-11f1-a033-a2aaf5066fab','Basketball','Sports'),('7338540e-e486-11f1-a033-a2aaf5066fab','Soccer','Sports'),('73385427-e486-11f1-a033-a2aaf5066fab','Cricket','Sports'),('7338543b-e486-11f1-a033-a2aaf5066fab','Fitness','Health'),('73385451-e486-11f1-a033-a2aaf5066fab','Cooking','Lifestyle'),('73385469-e486-11f1-a033-a2aaf5066fab','Reading','Lifestyle'),('73385480-e486-11f1-a033-a2aaf5066fab','Coding','Technology'),('73385495-e486-11f1-a033-a2aaf5066fab','Artificial Intelligence','Technology'),('733854b0-e486-11f1-a033-a2aaf5066fab','Web Development','Technology'),('733854c8-e486-11f1-a033-a2aaf5066fab','Volunteering','Community'),('d596539e-e703-11f1-8cda-07a93d3347ce','AI','Technology'),('d5965420-e703-11f1-8cda-07a93d3347ce','Sports','Activities');
/*!40000 ALTER TABLE `tb_interests` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-09  0:21:17
