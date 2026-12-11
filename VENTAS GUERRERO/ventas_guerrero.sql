-- MySQL dump 10.13  Distrib 8.0.43, for Win64 (x86_64)
--
-- Host: localhost    Database: ventas_guerrero
-- ------------------------------------------------------
-- Server version	8.0.43

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `almacen`
--

DROP TABLE IF EXISTS `almacen`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `almacen` (
  `Id` int NOT NULL AUTO_INCREMENT,
  `Nombre` varchar(100) NOT NULL,
  `Direccion` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`Id`),
  UNIQUE KEY `Nombre` (`Nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `almacen`
--

LOCK TABLES `almacen` WRITE;
/*!40000 ALTER TABLE `almacen` DISABLE KEYS */;
INSERT INTO `almacen` VALUES (1,'Almacén Principal','-'),(2,'Principal','Sede central');
/*!40000 ALTER TABLE `almacen` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `alumno`
--

DROP TABLE IF EXISTS `alumno`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `alumno` (
  `alucod` int NOT NULL AUTO_INCREMENT,
  `percod` int DEFAULT NULL,
  `famcod` int DEFAULT NULL,
  `grado` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `seccion` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `anio_ingreso` year DEFAULT NULL,
  PRIMARY KEY (`alucod`),
  KEY `fk_alumno_persona` (`percod`),
  KEY `fk_alumno_familia` (`famcod`),
  CONSTRAINT `fk_alumno_familia` FOREIGN KEY (`famcod`) REFERENCES `familia` (`famcod`),
  CONSTRAINT `fk_alumno_persona` FOREIGN KEY (`percod`) REFERENCES `persona` (`percod`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `alumno`
--

LOCK TABLES `alumno` WRITE;
/*!40000 ALTER TABLE `alumno` DISABLE KEYS */;
INSERT INTO `alumno` VALUES (6,1,1,'Segundo','A',2025);
/*!40000 ALTER TABLE `alumno` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `categorias`
--

DROP TABLE IF EXISTS `categorias`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categorias` (
  `IDCategoria` int NOT NULL AUTO_INCREMENT,
  `NombreCategoria` varchar(80) NOT NULL,
  `Descripcion` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`IDCategoria`),
  UNIQUE KEY `NombreCategoria` (`NombreCategoria`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categorias`
--

LOCK TABLES `categorias` WRITE;
/*!40000 ALTER TABLE `categorias` DISABLE KEYS */;
INSERT INTO `categorias` VALUES (1,'General','Categoría por defecto'),(2,'Abarrotes','Productos de abarrotes'),(3,'Bebidas','Bebidas envasadas'),(4,'Congelados',''),(5,'Carnes, Aves y Pescados','Carnes frescas y congeladas'),(6,'Frutas y Verduras','Frutas y verduras frescas'),(7,'Lácteos y Huevos','Lácteos, quesos y huevos'),(8,'Panadería y Pastelería','Panes y productos de pastelería'),(9,'Limpieza','Artículos de limpieza del hogar'),(10,'Cuidado Personal y Salud','Higiene y cuidado personal');
/*!40000 ALTER TABLE `categorias` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `clientes`
--

DROP TABLE IF EXISTS `clientes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `clientes` (
  `IDCliente` int NOT NULL AUTO_INCREMENT,
  `TipoDocId` tinyint DEFAULT NULL,
  `NroDoc` varchar(15) DEFAULT NULL,
  `Nombre` varchar(100) NOT NULL,
  `Apellido` varchar(100) DEFAULT NULL,
  `Direccion` varchar(200) DEFAULT NULL,
  `Telefono` varchar(30) DEFAULT NULL,
  `Email` varchar(120) DEFAULT NULL,
  `FechaRegistro` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `Estado` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`IDCliente`),
  UNIQUE KEY `uq_cli_doc` (`TipoDocId`,`NroDoc`),
  CONSTRAINT `clientes_ibfk_1` FOREIGN KEY (`TipoDocId`) REFERENCES `tipodocumentoidentidad` (`Id`) ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `clientes`
--

LOCK TABLES `clientes` WRITE;
/*!40000 ALTER TABLE `clientes` DISABLE KEYS */;
INSERT INTO `clientes` VALUES (1,1,'12345678','Juan','Pérez','Calle 1','900000000','juan.perez@example.com','2025-10-03 01:33:38',1),(2,1,'73133125','Yulisa','Nayra Guerrero','Urb. Bancarios','900057478','yulisaodalisnayraguerrero@gmail.com','2025-10-07 16:45:16',1),(3,NULL,NULL,'CLIENTE VARIOS',NULL,NULL,NULL,NULL,'2025-12-01 05:24:58',1);
/*!40000 ALTER TABLE `clientes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `comprobante`
--

DROP TABLE IF EXISTS `comprobante`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `comprobante` (
  `Id` bigint NOT NULL AUTO_INCREMENT,
  `IDVenta` bigint NOT NULL,
  `TipoCompId` tinyint NOT NULL,
  `Serie` varchar(8) NOT NULL,
  `Numero` varchar(12) NOT NULL,
  `FechaEmision` datetime NOT NULL,
  `Total` decimal(18,6) NOT NULL,
  `Estado` enum('EMITIDO','ANULADO') NOT NULL DEFAULT 'EMITIDO',
  PRIMARY KEY (`Id`),
  UNIQUE KEY `TipoCompId` (`TipoCompId`,`Serie`,`Numero`),
  KEY `IDVenta` (`IDVenta`),
  CONSTRAINT `comprobante_ibfk_1` FOREIGN KEY (`IDVenta`) REFERENCES `ventas` (`IDVenta`) ON DELETE CASCADE,
  CONSTRAINT `comprobante_ibfk_2` FOREIGN KEY (`TipoCompId`) REFERENCES `tipocomprobante` (`Id`) ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `comprobante`
--

LOCK TABLES `comprobante` WRITE;
/*!40000 ALTER TABLE `comprobante` DISABLE KEYS */;
INSERT INTO `comprobante` VALUES (1,1,2,'B001','00000001','2025-10-03 01:33:38',9.440000,'EMITIDO');
/*!40000 ALTER TABLE `comprobante` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cur_eva`
--

DROP TABLE IF EXISTS `cur_eva`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cur_eva` (
  `registro_id` int NOT NULL AUTO_INCREMENT,
  `salon_id` int DEFAULT NULL,
  `curso_id` int DEFAULT NULL,
  `periodo` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `eva` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  PRIMARY KEY (`registro_id`),
  UNIQUE KEY `uq_registros` (`salon_id`,`curso_id`,`periodo`,`eva`),
  KEY `fk_registros_curso` (`curso_id`),
  CONSTRAINT `fk_registros_curso` FOREIGN KEY (`curso_id`) REFERENCES `curso` (`curso_id`),
  CONSTRAINT `fk_registros_salon` FOREIGN KEY (`salon_id`) REFERENCES `salon` (`salon_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cur_eva`
--

LOCK TABLES `cur_eva` WRITE;
/*!40000 ALTER TABLE `cur_eva` DISABLE KEYS */;
INSERT INTO `cur_eva` VALUES (1,5,1,'2025','20'),(5,5,1,'Trimestre II','20'),(3,6,1,'2025','20');
/*!40000 ALTER TABLE `cur_eva` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cur_nota`
--

DROP TABLE IF EXISTS `cur_nota`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cur_nota` (
  `cur_nota_id` int NOT NULL AUTO_INCREMENT,
  `salon_id` int DEFAULT NULL,
  `curso_id` int DEFAULT NULL,
  `periodo` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `eva` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `alucod` int DEFAULT NULL,
  `nota` decimal(5,2) DEFAULT NULL,
  `usureg` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `fecreg` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`cur_nota_id`),
  UNIQUE KEY `uq_curnota` (`salon_id`,`curso_id`,`periodo`,`eva`,`alucod`),
  KEY `fk_curnota_curso` (`curso_id`),
  KEY `fk_curnota_alumno` (`alucod`),
  CONSTRAINT `fk_curnota_alumno` FOREIGN KEY (`alucod`) REFERENCES `alumno` (`alucod`),
  CONSTRAINT `fk_curnota_curso` FOREIGN KEY (`curso_id`) REFERENCES `curso` (`curso_id`),
  CONSTRAINT `fk_curnota_salon` FOREIGN KEY (`salon_id`) REFERENCES `salon` (`salon_id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cur_nota`
--

LOCK TABLES `cur_nota` WRITE;
/*!40000 ALTER TABLE `cur_nota` DISABLE KEYS */;
INSERT INTO `cur_nota` VALUES (10,6,1,'2025','Parcial 1',6,20.00,'Juan','2025-11-30 19:22:40');
/*!40000 ALTER TABLE `cur_nota` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `curriculo`
--

DROP TABLE IF EXISTS `curriculo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `curriculo` (
  `curriculo_id` int NOT NULL AUTO_INCREMENT,
  `anio` year DEFAULT NULL,
  `nivel` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `grado` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `curso_id` int DEFAULT NULL,
  PRIMARY KEY (`curriculo_id`),
  KEY `fk_curriculo_curso` (`curso_id`),
  CONSTRAINT `fk_curriculo_curso` FOREIGN KEY (`curso_id`) REFERENCES `curso` (`curso_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `curriculo`
--

LOCK TABLES `curriculo` WRITE;
/*!40000 ALTER TABLE `curriculo` DISABLE KEYS */;
INSERT INTO `curriculo` VALUES (1,2025,'Secundaria','2d',1);
/*!40000 ALTER TABLE `curriculo` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `curso`
--

DROP TABLE IF EXISTS `curso`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `curso` (
  `curso_id` int NOT NULL AUTO_INCREMENT,
  `cunom` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `curabr` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  PRIMARY KEY (`curso_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `curso`
--

LOCK TABLES `curso` WRITE;
/*!40000 ALTER TABLE `curso` DISABLE KEYS */;
INSERT INTO `curso` VALUES (1,'Matemática','M');
/*!40000 ALTER TABLE `curso` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `detalleventas`
--

DROP TABLE IF EXISTS `detalleventas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `detalleventas` (
  `IDDetalleVenta` bigint NOT NULL AUTO_INCREMENT,
  `IDVenta` bigint NOT NULL,
  `IDProducto` int NOT NULL,
  `CantidadVendida` decimal(18,6) NOT NULL,
  `PrecioUnitario` decimal(18,6) NOT NULL,
  `Descuento` decimal(18,6) NOT NULL DEFAULT '0.000000',
  `ImpuestoId` tinyint NOT NULL,
  `IgvMonto` decimal(18,6) NOT NULL DEFAULT '0.000000',
  `TotalLinea` decimal(18,6) NOT NULL,
  PRIMARY KEY (`IDDetalleVenta`),
  KEY `IDVenta` (`IDVenta`),
  KEY `IDProducto` (`IDProducto`),
  KEY `ImpuestoId` (`ImpuestoId`),
  CONSTRAINT `detalleventas_ibfk_1` FOREIGN KEY (`IDVenta`) REFERENCES `ventas` (`IDVenta`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `detalleventas_ibfk_2` FOREIGN KEY (`IDProducto`) REFERENCES `productos` (`IDProducto`) ON UPDATE CASCADE,
  CONSTRAINT `detalleventas_ibfk_3` FOREIGN KEY (`ImpuestoId`) REFERENCES `impuesto` (`Id`) ON UPDATE CASCADE,
  CONSTRAINT `detalleventas_chk_1` CHECK (((`CantidadVendida` > 0) and (`PrecioUnitario` >= 0)))
) ENGINE=InnoDB AUTO_INCREMENT=47 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `detalleventas`
--

LOCK TABLES `detalleventas` WRITE;
/*!40000 ALTER TABLE `detalleventas` DISABLE KEYS */;
INSERT INTO `detalleventas` VALUES (1,1,1,2.000000,4.000000,0.000000,1,1.440000,9.440000),(2,13,37,1.000000,9.200000,0.000000,1,1.403390,9.200000),(3,14,36,1.000000,4.800000,0.000000,1,0.732203,4.800000),(4,14,40,1.000000,7.500000,0.000000,1,1.144068,7.500000),(5,14,41,1.000000,7.300000,0.000000,1,1.113559,7.300000),(6,15,66,1.000000,25.500000,0.000000,1,3.889831,25.500000),(7,15,43,1.000000,5.900000,0.000000,1,0.900000,5.900000),(8,16,37,1.000000,9.200000,0.000000,1,1.403390,9.200000),(9,16,38,1.000000,8.700000,0.000000,1,1.327119,8.700000),(10,17,49,1.000000,6.900000,0.000000,1,1.052542,6.900000),(11,17,54,1.000000,10.900000,0.000000,1,1.662712,10.900000),(12,17,66,1.000000,25.500000,0.000000,1,3.889831,25.500000),(13,18,39,1.000000,4.900000,0.000000,1,0.747458,4.900000),(14,19,39,2.000000,4.900000,0.000000,1,1.494915,9.800000),(15,20,37,1.000000,9.200000,0.000000,1,1.403390,9.200000),(16,21,50,1.000000,3.200000,0.000000,1,0.488136,3.200000),(17,22,55,1.000000,9.500000,0.000000,1,1.449153,9.500000),(18,23,39,1.000000,4.900000,0.000000,1,0.747458,4.900000),(19,23,40,1.000000,7.500000,0.000000,1,1.144068,7.500000),(20,23,57,1.000000,9.900000,0.000000,1,1.510169,9.900000),(21,23,56,1.000000,8.900000,0.000000,1,1.357627,8.900000),(22,23,55,1.000000,9.500000,0.000000,1,1.449153,9.500000),(23,24,38,1.000000,8.700000,0.000000,1,1.327119,8.700000),(24,24,39,1.000000,4.900000,0.000000,1,0.747458,4.900000),(25,24,63,1.000000,15.900000,0.000000,1,2.425424,15.900000),(26,24,60,1.000000,7.200000,0.000000,1,1.098305,7.200000),(27,24,55,1.000000,9.500000,0.000000,1,1.449153,9.500000),(28,24,49,1.000000,6.900000,0.000000,1,1.052542,6.900000),(29,25,57,1.000000,9.900000,0.000000,1,1.510169,9.900000),(30,25,64,1.000000,4.200000,0.000000,1,0.640678,4.200000),(31,25,59,1.000000,7.800000,0.000000,1,1.189831,7.800000),(32,26,39,1.000000,4.900000,0.000000,1,0.747458,4.900000),(33,26,45,1.000000,13.500000,0.000000,1,2.059322,13.500000),(34,26,46,1.000000,14.900000,0.000000,1,2.272881,14.900000),(35,26,47,1.000000,19.900000,0.000000,1,3.035593,19.900000),(36,27,40,1.000000,7.500000,0.000000,1,1.144068,7.500000),(37,27,53,2.000000,9.900000,0.000000,1,3.020339,19.800000),(38,28,36,3.000000,4.800000,0.000000,1,2.196610,14.400000),(39,28,38,2.000000,8.700000,0.000000,1,2.654237,17.400000),(40,28,39,1.000000,4.900000,0.000000,1,0.747458,4.900000),(41,29,38,1.000000,8.700000,0.000000,1,1.327119,8.700000),(42,29,37,1.000000,9.200000,0.000000,1,1.403390,9.200000),(43,30,36,5.000000,4.800000,0.000000,1,3.661017,24.000000),(44,31,38,1.000000,8.700000,0.000000,1,1.327119,8.700000),(45,31,39,1.000000,4.900000,0.000000,1,0.747458,4.900000),(46,31,40,1.000000,7.500000,0.000000,1,1.144068,7.500000);
/*!40000 ALTER TABLE `detalleventas` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `familia`
--

DROP TABLE IF EXISTS `familia`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `familia` (
  `famcod` int NOT NULL AUTO_INCREMENT,
  `familia` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `direccion` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `telefono` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  PRIMARY KEY (`famcod`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `familia`
--

LOCK TABLES `familia` WRITE;
/*!40000 ALTER TABLE `familia` DISABLE KEYS */;
INSERT INTO `familia` VALUES (1,'Velasquez Lastra','Jr. Limatambo 895','950295286');
/*!40000 ALTER TABLE `familia` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `impuesto`
--

DROP TABLE IF EXISTS `impuesto`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `impuesto` (
  `Id` tinyint NOT NULL AUTO_INCREMENT,
  `Nombre` varchar(40) NOT NULL,
  `Tasa` decimal(5,4) NOT NULL,
  `CodigoSunat` varchar(5) DEFAULT NULL,
  PRIMARY KEY (`Id`),
  UNIQUE KEY `Nombre` (`Nombre`,`Tasa`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `impuesto`
--

LOCK TABLES `impuesto` WRITE;
/*!40000 ALTER TABLE `impuesto` DISABLE KEYS */;
INSERT INTO `impuesto` VALUES (1,'IGV',0.1800,'1000'),(2,'EXONERADO',0.0000,'9997'),(3,'INAFECTO',0.0000,'9998'),(5,'IGV 18%',0.1800,'1000');
/*!40000 ALTER TABLE `impuesto` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inventario`
--

DROP TABLE IF EXISTS `inventario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventario` (
  `IDMovimiento` bigint NOT NULL AUTO_INCREMENT,
  `IDProducto` int NOT NULL,
  `AlmacenId` int NOT NULL,
  `TipoMovimiento` enum('IN','OUT','AJUSTE','INICIAL') NOT NULL,
  `OrigenTipo` enum('COMPRA','VENTA','TRANSFER','AJUSTE','INICIAL','NC') DEFAULT NULL,
  `OrigenId` bigint DEFAULT NULL,
  `Cantidad` decimal(18,6) NOT NULL,
  `FechaMovimiento` datetime NOT NULL,
  `CostoUnitario` decimal(18,6) NOT NULL,
  `CostoTotal` decimal(18,6) GENERATED ALWAYS AS ((`Cantidad` * `CostoUnitario`)) STORED,
  `UsuarioResponsable` int DEFAULT NULL,
  PRIMARY KEY (`IDMovimiento`),
  KEY `IDProducto` (`IDProducto`),
  KEY `AlmacenId` (`AlmacenId`),
  KEY `UsuarioResponsable` (`UsuarioResponsable`),
  CONSTRAINT `inventario_ibfk_1` FOREIGN KEY (`IDProducto`) REFERENCES `productos` (`IDProducto`) ON UPDATE CASCADE,
  CONSTRAINT `inventario_ibfk_2` FOREIGN KEY (`AlmacenId`) REFERENCES `almacen` (`Id`) ON UPDATE CASCADE,
  CONSTRAINT `inventario_ibfk_3` FOREIGN KEY (`UsuarioResponsable`) REFERENCES `usuarios` (`IDUsuario`) ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inventario`
--

LOCK TABLES `inventario` WRITE;
/*!40000 ALTER TABLE `inventario` DISABLE KEYS */;
INSERT INTO `inventario` (`IDMovimiento`, `IDProducto`, `AlmacenId`, `TipoMovimiento`, `OrigenTipo`, `OrigenId`, `Cantidad`, `FechaMovimiento`, `CostoUnitario`, `UsuarioResponsable`) VALUES (1,1,1,'IN','INICIAL',NULL,100.000000,'2025-10-03 01:33:38',3.000000,NULL),(2,1,1,'OUT','VENTA',1,2.000000,'2025-10-03 01:33:38',3.000000,NULL),(3,3,1,'INICIAL','INICIAL',NULL,50.000000,'2025-10-07 15:24:04',8.700000,NULL);
/*!40000 ALTER TABLE `inventario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `matricula`
--

DROP TABLE IF EXISTS `matricula`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `matricula` (
  `matcod` int NOT NULL AUTO_INCREMENT,
  `salon_id` int DEFAULT NULL,
  `percod` int NOT NULL,
  `periodo` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `estado` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `seccion` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `numord` int DEFAULT NULL,
  `usucod` int DEFAULT NULL,
  `sitaca` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  PRIMARY KEY (`matcod`),
  UNIQUE KEY `uq_matricula` (`salon_id`,`percod`),
  KEY `fk_matricula_alumno` (`percod`),
  CONSTRAINT `fk_matricula_alumno` FOREIGN KEY (`percod`) REFERENCES `alumno` (`alucod`),
  CONSTRAINT `fk_matricula_salon` FOREIGN KEY (`salon_id`) REFERENCES `salon` (`salon_id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `matricula`
--

LOCK TABLES `matricula` WRITE;
/*!40000 ALTER TABLE `matricula` DISABLE KEYS */;
INSERT INTO `matricula` VALUES (7,5,6,'2025','Nuevo','A',1,1,'1');
/*!40000 ALTER TABLE `matricula` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `metodopago`
--

DROP TABLE IF EXISTS `metodopago`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `metodopago` (
  `Id` tinyint NOT NULL AUTO_INCREMENT,
  `Nombre` varchar(40) NOT NULL,
  PRIMARY KEY (`Id`),
  UNIQUE KEY `Nombre` (`Nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `metodopago`
--

LOCK TABLES `metodopago` WRITE;
/*!40000 ALTER TABLE `metodopago` DISABLE KEYS */;
INSERT INTO `metodopago` VALUES (1,'EFECTIVO'),(4,'PLIN'),(2,'TARJETA'),(5,'TRANSFERENCIA'),(3,'YAPE');
/*!40000 ALTER TABLE `metodopago` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `moneda`
--

DROP TABLE IF EXISTS `moneda`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `moneda` (
  `Id` tinyint NOT NULL AUTO_INCREMENT,
  `Codigo` char(3) NOT NULL,
  `Nombre` varchar(30) NOT NULL,
  PRIMARY KEY (`Id`),
  UNIQUE KEY `Codigo` (`Codigo`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `moneda`
--

LOCK TABLES `moneda` WRITE;
/*!40000 ALTER TABLE `moneda` DISABLE KEYS */;
INSERT INTO `moneda` VALUES (1,'PEN','Sol peruano');
/*!40000 ALTER TABLE `moneda` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pago`
--

DROP TABLE IF EXISTS `pago`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pago` (
  `Id` bigint NOT NULL AUTO_INCREMENT,
  `IDVenta` bigint NOT NULL,
  `Fecha` datetime NOT NULL,
  `MetodoPagoId` tinyint NOT NULL,
  `MonedaId` tinyint NOT NULL,
  `Monto` decimal(18,2) NOT NULL,
  `Referencia` varchar(100) DEFAULT NULL,
  `Estado` enum('REGISTRADO','ANULADO') NOT NULL DEFAULT 'REGISTRADO',
  PRIMARY KEY (`Id`),
  KEY `IDVenta` (`IDVenta`),
  KEY `MetodoPagoId` (`MetodoPagoId`),
  KEY `MonedaId` (`MonedaId`),
  CONSTRAINT `pago_ibfk_1` FOREIGN KEY (`IDVenta`) REFERENCES `ventas` (`IDVenta`) ON DELETE CASCADE,
  CONSTRAINT `pago_ibfk_2` FOREIGN KEY (`MetodoPagoId`) REFERENCES `metodopago` (`Id`) ON UPDATE CASCADE,
  CONSTRAINT `pago_ibfk_3` FOREIGN KEY (`MonedaId`) REFERENCES `moneda` (`Id`) ON UPDATE CASCADE,
  CONSTRAINT `pago_chk_1` CHECK ((`Monto` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pago`
--

LOCK TABLES `pago` WRITE;
/*!40000 ALTER TABLE `pago` DISABLE KEYS */;
INSERT INTO `pago` VALUES (1,1,'2025-10-03 01:33:38',1,1,9.44,'Caja 1','REGISTRADO');
/*!40000 ALTER TABLE `pago` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `persona`
--

DROP TABLE IF EXISTS `persona`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `persona` (
  `percod` int NOT NULL AUTO_INCREMENT,
  `sexo` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `dni` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `direccion` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `ape_paterno` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `ape_materno` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `nombres` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `telefono` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  PRIMARY KEY (`percod`),
  UNIQUE KEY `dni` (`dni`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `persona`
--

LOCK TABLES `persona` WRITE;
/*!40000 ALTER TABLE `persona` DISABLE KEYS */;
INSERT INTO `persona` VALUES (1,'M','42757464','Jr. Limatambo','Velasquez','Herrera','Juan Carlos','950295286'),(3,'F','42755500','Jr.Limatambo','Velasquez','Lastra','Milagros','950295286');
/*!40000 ALTER TABLE `persona` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `personal`
--

DROP TABLE IF EXISTS `personal`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `personal` (
  `empcod` int NOT NULL AUTO_INCREMENT,
  `percod` int DEFAULT NULL,
  `carrera` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `fech_ingreso` date DEFAULT NULL,
  PRIMARY KEY (`empcod`),
  KEY `fk_personal_persona` (`percod`),
  CONSTRAINT `fk_personal_persona` FOREIGN KEY (`percod`) REFERENCES `persona` (`percod`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `personal`
--

LOCK TABLES `personal` WRITE;
/*!40000 ALTER TABLE `personal` DISABLE KEYS */;
INSERT INTO `personal` VALUES (1,1,'Ing. Sistemas','2025-12-01');
/*!40000 ALTER TABLE `personal` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `productos`
--

DROP TABLE IF EXISTS `productos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `productos` (
  `IDProducto` int NOT NULL AUTO_INCREMENT,
  `SKU` varchar(40) DEFAULT NULL,
  `Barcode` varchar(40) DEFAULT NULL,
  `Nombre` varchar(160) NOT NULL,
  `Descripcion` varchar(250) DEFAULT NULL,
  `PrecioUnitario` decimal(18,6) NOT NULL DEFAULT '0.000000',
  `StockMinimo` decimal(18,6) NOT NULL DEFAULT '0.000000',
  `IDCategoria` int DEFAULT NULL,
  `UnidadBaseId` smallint DEFAULT NULL,
  `ImpuestoId` tinyint NOT NULL,
  `CostoPromedio` decimal(18,6) NOT NULL DEFAULT '0.000000',
  `Activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`IDProducto`),
  UNIQUE KEY `SKU` (`SKU`),
  UNIQUE KEY `Barcode` (`Barcode`),
  KEY `IDCategoria` (`IDCategoria`),
  KEY `UnidadBaseId` (`UnidadBaseId`),
  KEY `ImpuestoId` (`ImpuestoId`),
  CONSTRAINT `productos_ibfk_1` FOREIGN KEY (`IDCategoria`) REFERENCES `categorias` (`IDCategoria`) ON UPDATE CASCADE,
  CONSTRAINT `productos_ibfk_2` FOREIGN KEY (`UnidadBaseId`) REFERENCES `unidadmedida` (`Id`) ON UPDATE CASCADE,
  CONSTRAINT `productos_ibfk_3` FOREIGN KEY (`ImpuestoId`) REFERENCES `impuesto` (`Id`) ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=68 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `productos`
--

LOCK TABLES `productos` WRITE;
/*!40000 ALTER TABLE `productos` DISABLE KEYS */;
INSERT INTO `productos` VALUES (1,'ARROZ001','775000000001','Arroz Extra 1kg','Bolsa 1kg',4.000000,5.000000,1,1,1,3.000000,1),(2,'ACEITE002','775000000002','Aceite Vegetal PRIMOR 900ml',NULL,9.200000,80.000000,2,4,1,0.000000,1),(3,'AZUCAR003','775000000003','Azúcar Rubia Bells 2kg',NULL,8.700000,50.000000,2,3,1,8.700000,1),(36,'ABAR001','775000000035','Arroz Extra COSTEÑO Bolsa 750 g','COSTEÑO · Abarrotes',4.800000,5.000000,2,3,1,4.000000,1),(37,'ABAR002','775000000034','Aceite Vegetal Premium PRIMOR 900 ml','PRIMOR · Abarrotes',9.200000,5.000000,2,4,1,8.000000,1),(38,'ABAR003','775000000033','Azúcar Rubia BELL\'S Bolsa 2 Kg','BELL\'S · Abarrotes',8.700000,5.000000,2,3,1,7.500000,1),(39,'ABAR004','775000000032','Galletas de Soda SAN JORGE 6+1','SAN JORGE · Abarrotes',4.900000,5.000000,2,1,1,4.000000,1),(40,'BEBI001','775000000031','Gaseosa Coca-Cola 1.5 L','COCA-COLA · Bebidas',7.500000,5.000000,3,4,1,6.500000,1),(41,'BEBI002','775000000030','Inca Kola 1.5 L','INCA KOLA · Bebidas',7.300000,5.000000,3,4,1,6.300000,1),(42,'BEBI003','775000000029','Agua Mineral CIELO 2.5 L','CIELO · Bebidas',4.200000,5.000000,3,4,1,3.500000,1),(43,'BEBI004','775000000028','Jugo FRUGOS 1 L Durazno','FRUGOS · Bebidas',5.900000,5.000000,3,4,1,5.000000,1),(44,'CARNE001','775000000027','Pechuga de pollo 1 Kg (bandeja)','CAMPO · Carnes',16.900000,5.000000,5,3,1,14.000000,1),(45,'CARNE002','775000000026','Carne molida 500 g','CAMPO · Carnes',13.500000,5.000000,5,3,1,11.000000,1),(46,'CARNE003','775000000025','Filete de Merluza 500 g (congelado)','MAR · Pescados',14.900000,5.000000,5,3,1,12.000000,1),(47,'CARNE004','775000000024','Chuleta de cerdo 1 Kg','CERDO · Carnes',19.900000,5.000000,5,3,1,16.000000,1),(48,'FRVE001','775000000023','Plátano de Isla 1 Kg','CAMPO · Frutas',4.800000,5.000000,6,3,1,4.000000,1),(49,'FRVE002','775000000022','Manzana Royal 1 Kg','CAMPO · Frutas',6.900000,5.000000,6,3,1,6.000000,1),(50,'FRVE003','775000000021','Papa Canchan 1 Kg','CAMPO · Verduras',3.200000,5.000000,6,3,1,2.500000,1),(51,'FRVE004','775000000020','Cebolla Roja 1 Kg','CAMPO · Verduras',2.900000,5.000000,6,3,1,2.300000,1),(52,'LACT001','775000000019','Leche Evaporada GLORIA 400 g','GLORIA · Lácteos',4.200000,5.000000,7,1,1,3.500000,1),(53,'LACT002','775000000018','Yogurt Batido LAIVE Fresa 1 L','LAIVE · Lácteos',9.900000,5.000000,7,4,1,8.000000,1),(54,'LACT003','775000000017','Queso Bonlé Edam 250 g','BONLE · Lácteos',10.900000,5.000000,7,1,1,9.000000,1),(55,'LACT004','775000000016','Huevo de gallina A x 15 und','GRANJA · Huevos',9.500000,5.000000,7,1,1,8.000000,1),(56,'PANA001','775000000015','Pan de Molde BIMBO Blanco 630 g','BIMBO · Panadería',8.900000,5.000000,8,1,1,7.500000,1),(57,'PANA002','775000000014','Pan Integral BIMBO 600 g','BIMBO · Panadería',9.900000,5.000000,8,1,1,8.500000,1),(58,'PANA003','775000000013','Baguette Artesanal 250 g','ARTESAN · Panadería',4.500000,5.000000,8,1,1,3.800000,1),(59,'PANA004','775000000012','Queque Vainilla 450 g','DULZURA · Pastelería',7.800000,5.000000,8,1,1,6.500000,1),(60,'LIMP001','775000000011','Detergente ACE 800 g','ACE · Limpieza',7.200000,5.000000,9,1,1,6.000000,1),(61,'LIMP002','775000000010','Lavavajillas SAPOLIO 1 L','SAPOLIO · Limpieza',6.500000,5.000000,9,4,1,5.300000,1),(62,'LIMP003','775000000009','Lejía CLOROX 2 L','CLOROX · Limpieza',5.400000,5.000000,9,4,1,4.200000,1),(63,'LIMP004','775000000008','Papel Higiénico ELITE 12 rollos','ELITE · Higiene',15.900000,5.000000,9,1,1,13.000000,1),(64,'CUID001','775000000007','Pasta Dental COLGATE Triple Acción 90 g','COLGATE · Cuidado personal',4.200000,5.000000,10,1,1,3.500000,1),(65,'CUID002','775000000006','Shampoo Head&Shoulders 375 ml','H&S · Cuidado personal',16.900000,5.000000,10,1,1,14.000000,1),(66,'CUID003','775000000005','Crema Corporal NIVEA Soft 400 ml','NIVEA · Cuidado personal',25.500000,5.000000,10,1,1,21.000000,1),(67,'CUID004','775000000004','Toallas Higiénicas 10 und','NOSOTRAS · Cuidado personal',5.800000,5.000000,10,1,1,4.800000,1);
/*!40000 ALTER TABLE `productos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `productosproveedores`
--

DROP TABLE IF EXISTS `productosproveedores`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `productosproveedores` (
  `IDProducto` int NOT NULL,
  `IDProveedor` int NOT NULL,
  `PrecioUltimo` decimal(18,6) DEFAULT NULL,
  `CodigoProveedor` varchar(60) DEFAULT NULL,
  PRIMARY KEY (`IDProducto`,`IDProveedor`),
  KEY `IDProveedor` (`IDProveedor`),
  CONSTRAINT `productosproveedores_ibfk_1` FOREIGN KEY (`IDProducto`) REFERENCES `productos` (`IDProducto`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `productosproveedores_ibfk_2` FOREIGN KEY (`IDProveedor`) REFERENCES `proveedores` (`IDProveedor`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `productosproveedores`
--

LOCK TABLES `productosproveedores` WRITE;
/*!40000 ALTER TABLE `productosproveedores` DISABLE KEYS */;
/*!40000 ALTER TABLE `productosproveedores` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `proveedores`
--

DROP TABLE IF EXISTS `proveedores`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `proveedores` (
  `IDProveedor` int NOT NULL AUTO_INCREMENT,
  `RUC` char(11) DEFAULT NULL,
  `Nombre` varchar(160) NOT NULL,
  `Contacto` varchar(120) DEFAULT NULL,
  `Telefono` varchar(30) DEFAULT NULL,
  `Email` varchar(120) DEFAULT NULL,
  `Direccion` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`IDProveedor`),
  UNIQUE KEY `uq_prov_ruc` (`RUC`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `proveedores`
--

LOCK TABLES `proveedores` WRITE;
/*!40000 ALTER TABLE `proveedores` DISABLE KEYS */;
/*!40000 ALTER TABLE `proveedores` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `rol`
--

DROP TABLE IF EXISTS `rol`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `rol` (
  `Id` int NOT NULL AUTO_INCREMENT,
  `Nombre` varchar(40) NOT NULL,
  PRIMARY KEY (`Id`),
  UNIQUE KEY `Nombre` (`Nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `rol`
--

LOCK TABLES `rol` WRITE;
/*!40000 ALTER TABLE `rol` DISABLE KEYS */;
INSERT INTO `rol` VALUES (6,'ADMIN'),(4,'ALMACENERO'),(2,'CAJERO'),(7,'TRABAJADOR'),(3,'VENDEDOR');
/*!40000 ALTER TABLE `rol` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `salon`
--

DROP TABLE IF EXISTS `salon`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `salon` (
  `salon_id` int NOT NULL AUTO_INCREMENT,
  `anio` year DEFAULT NULL,
  `nivel` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `grado` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `seccion` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `tutor` int DEFAULT NULL,
  `periodo` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `turno` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  PRIMARY KEY (`salon_id`),
  UNIQUE KEY `uq_salon` (`anio`,`nivel`,`grado`,`seccion`,`periodo`),
  KEY `fk_salon_tutor` (`tutor`),
  CONSTRAINT `fk_salon_tutor` FOREIGN KEY (`tutor`) REFERENCES `personal` (`empcod`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `salon`
--

LOCK TABLES `salon` WRITE;
/*!40000 ALTER TABLE `salon` DISABLE KEYS */;
INSERT INTO `salon` VALUES (5,2025,'II','Segundo','A',1,'Trimestre II','Tarde'),(6,2025,'Primaria','2do','A',1,'Trimestre II','Tarde');
/*!40000 ALTER TABLE `salon` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `seriecorrelativo`
--

DROP TABLE IF EXISTS `seriecorrelativo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `seriecorrelativo` (
  `Id` bigint NOT NULL AUTO_INCREMENT,
  `TipoCompId` tinyint NOT NULL,
  `Serie` varchar(8) NOT NULL,
  `CorrelativoActual` bigint NOT NULL DEFAULT '0',
  PRIMARY KEY (`Id`),
  UNIQUE KEY `TipoCompId` (`TipoCompId`,`Serie`),
  CONSTRAINT `seriecorrelativo_ibfk_1` FOREIGN KEY (`TipoCompId`) REFERENCES `tipocomprobante` (`Id`) ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `seriecorrelativo`
--

LOCK TABLES `seriecorrelativo` WRITE;
/*!40000 ALTER TABLE `seriecorrelativo` DISABLE KEYS */;
INSERT INTO `seriecorrelativo` VALUES (1,2,'B001',0),(2,1,'F001',0),(4,1,'B001',0);
/*!40000 ALTER TABLE `seriecorrelativo` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `stock`
--

DROP TABLE IF EXISTS `stock`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stock` (
  `ProductoId` int NOT NULL,
  `AlmacenId` int NOT NULL,
  `Cantidad` decimal(18,6) NOT NULL DEFAULT '0.000000',
  `CostoPromedio` decimal(18,6) NOT NULL DEFAULT '0.000000',
  PRIMARY KEY (`ProductoId`,`AlmacenId`),
  KEY `AlmacenId` (`AlmacenId`),
  CONSTRAINT `stock_ibfk_1` FOREIGN KEY (`ProductoId`) REFERENCES `productos` (`IDProducto`) ON UPDATE CASCADE,
  CONSTRAINT `stock_ibfk_2` FOREIGN KEY (`AlmacenId`) REFERENCES `almacen` (`Id`) ON UPDATE CASCADE,
  CONSTRAINT `stock_chk_1` CHECK ((`Cantidad` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `stock`
--

LOCK TABLES `stock` WRITE;
/*!40000 ALTER TABLE `stock` DISABLE KEYS */;
INSERT INTO `stock` VALUES (1,1,98.000000,3.000000),(2,1,100.000000,9.200000),(3,1,50.000000,8.700000),(36,1,91.000000,4.000000),(37,1,96.000000,8.000000),(38,1,94.000000,7.500000),(39,1,92.000000,4.000000),(40,1,96.000000,6.500000),(41,1,99.000000,6.300000),(42,1,100.000000,3.500000),(43,1,99.000000,5.000000),(44,1,100.000000,14.000000),(45,1,99.000000,11.000000),(46,1,99.000000,12.000000),(47,1,99.000000,16.000000),(48,1,100.000000,4.000000),(49,1,98.000000,6.000000),(50,1,99.000000,2.500000),(51,1,100.000000,2.300000),(52,1,100.000000,3.500000),(53,1,98.000000,8.000000),(54,1,99.000000,9.000000),(55,1,97.000000,8.000000),(56,1,99.000000,7.500000),(57,1,98.000000,8.500000),(58,1,100.000000,3.800000),(59,1,99.000000,6.500000),(60,1,99.000000,6.000000),(61,1,100.000000,5.300000),(62,1,100.000000,4.200000),(63,1,99.000000,13.000000),(64,1,99.000000,3.500000),(65,1,100.000000,14.000000),(66,1,98.000000,21.000000),(67,1,100.000000,4.800000);
/*!40000 ALTER TABLE `stock` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tipocomprobante`
--

DROP TABLE IF EXISTS `tipocomprobante`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tipocomprobante` (
  `Id` tinyint NOT NULL AUTO_INCREMENT,
  `CodigoSunat` varchar(4) NOT NULL,
  `Nombre` varchar(40) NOT NULL,
  PRIMARY KEY (`Id`),
  UNIQUE KEY `CodigoSunat` (`CodigoSunat`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tipocomprobante`
--

LOCK TABLES `tipocomprobante` WRITE;
/*!40000 ALTER TABLE `tipocomprobante` DISABLE KEYS */;
INSERT INTO `tipocomprobante` VALUES (1,'01','FACTURA'),(2,'03','BOLETA'),(3,'07','NOTA DE CRÉDITO'),(4,'08','NOTA DE DÉBITO');
/*!40000 ALTER TABLE `tipocomprobante` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tipodocumentoidentidad`
--

DROP TABLE IF EXISTS `tipodocumentoidentidad`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tipodocumentoidentidad` (
  `Id` tinyint NOT NULL AUTO_INCREMENT,
  `Codigo` varchar(4) NOT NULL,
  `Nombre` varchar(40) NOT NULL,
  PRIMARY KEY (`Id`),
  UNIQUE KEY `Codigo` (`Codigo`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tipodocumentoidentidad`
--

LOCK TABLES `tipodocumentoidentidad` WRITE;
/*!40000 ALTER TABLE `tipodocumentoidentidad` DISABLE KEYS */;
INSERT INTO `tipodocumentoidentidad` VALUES (1,'DNI','Documento Nacional de Identidad'),(2,'RUC','Registro Único de Contribuyentes'),(3,'CE','Carné de Extranjería'),(4,'PAS','Pasaporte');
/*!40000 ALTER TABLE `tipodocumentoidentidad` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `unidadmedida`
--

DROP TABLE IF EXISTS `unidadmedida`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `unidadmedida` (
  `Id` smallint NOT NULL AUTO_INCREMENT,
  `Codigo` varchar(10) NOT NULL,
  `Nombre` varchar(50) NOT NULL,
  `FactorBase` decimal(18,6) NOT NULL DEFAULT '1.000000',
  PRIMARY KEY (`Id`),
  UNIQUE KEY `Codigo` (`Codigo`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `unidadmedida`
--

LOCK TABLES `unidadmedida` WRITE;
/*!40000 ALTER TABLE `unidadmedida` DISABLE KEYS */;
INSERT INTO `unidadmedida` VALUES (1,'UND','Unidad',1.000000),(2,'CJ','Caja',1.000000),(3,'KG','Kilogramo',1.000000),(4,'LT','Litro',1.000000);
/*!40000 ALTER TABLE `unidadmedida` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario`
--

DROP TABLE IF EXISTS `usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario` (
  `cod` int NOT NULL AUTO_INCREMENT,
  `usuario` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `clave` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `perfil` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `estado` tinyint NOT NULL DEFAULT '1',
  `empcod` int DEFAULT NULL,
  PRIMARY KEY (`cod`),
  UNIQUE KEY `usuario` (`usuario`),
  UNIQUE KEY `uq_usuario_empcod` (`empcod`),
  CONSTRAINT `fk_usuario_personal` FOREIGN KEY (`empcod`) REFERENCES `personal` (`empcod`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario`
--

LOCK TABLES `usuario` WRITE;
/*!40000 ALTER TABLE `usuario` DISABLE KEYS */;
INSERT INTO `usuario` VALUES (1,'admin','admin123','ADMIN',1,NULL),(2,'juan','juan123','ADMIN',1,NULL);
/*!40000 ALTER TABLE `usuario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuariorol`
--

DROP TABLE IF EXISTS `usuariorol`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuariorol` (
  `UsuarioId` int NOT NULL,
  `RolId` int NOT NULL,
  PRIMARY KEY (`UsuarioId`,`RolId`),
  KEY `RolId` (`RolId`),
  CONSTRAINT `usuariorol_ibfk_1` FOREIGN KEY (`UsuarioId`) REFERENCES `usuarios` (`IDUsuario`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `usuariorol_ibfk_2` FOREIGN KEY (`RolId`) REFERENCES `rol` (`Id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuariorol`
--

LOCK TABLES `usuariorol` WRITE;
/*!40000 ALTER TABLE `usuariorol` DISABLE KEYS */;
INSERT INTO `usuariorol` VALUES (5,2),(2,6),(3,7);
/*!40000 ALTER TABLE `usuariorol` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuarios`
--

DROP TABLE IF EXISTS `usuarios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuarios` (
  `IDUsuario` int NOT NULL AUTO_INCREMENT,
  `NombreUsuario` varchar(40) NOT NULL,
  `HashPassword` varchar(255) NOT NULL,
  `Email` varchar(120) DEFAULT NULL,
  `Estado` tinyint(1) NOT NULL DEFAULT '1',
  `CreatedAt` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `UpdatedAt` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`IDUsuario`),
  UNIQUE KEY `NombreUsuario` (`NombreUsuario`),
  UNIQUE KEY `Email` (`Email`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuarios`
--

LOCK TABLES `usuarios` WRITE;
/*!40000 ALTER TABLE `usuarios` DISABLE KEYS */;
INSERT INTO `usuarios` VALUES (2,'admin','$2a$10$tyPURn9D8qDR2pXmWshTD.Z/0xED6Di1QwP3DxvJ8QkCBDdz92lV2','admin@demo.local',1,'2025-11-04 16:54:10','2025-11-04 17:47:43'),(3,'operario','$2a$10$ZVN9vet4gAlzLzt06.qJ9.pQFfNVMqeA12yDbzCZcrTgnKjueBaEa','oper@demo.local',1,'2025-11-04 16:54:10','2025-12-01 06:10:19'),(5,'cajero2','$2a$10$zjpPTnaBI0hUxBa1Mh4OrufoJyjRaViHSKOYIkTOqbiopYvqZn88q','cajero2@demo.com',1,'2025-11-05 00:15:14','2025-11-05 01:55:04');
/*!40000 ALTER TABLE `usuarios` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ventas`
--

DROP TABLE IF EXISTS `ventas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ventas` (
  `IDVenta` bigint NOT NULL AUTO_INCREMENT,
  `FechaVenta` datetime NOT NULL,
  `IDCliente` int NOT NULL,
  `IDUsuario` int DEFAULT NULL,
  `TipoCompId` tinyint NOT NULL,
  `Serie` varchar(8) NOT NULL,
  `Numero` varchar(12) NOT NULL,
  `MonedaId` tinyint NOT NULL,
  `CondicionPago` enum('CONTADO','CREDITO') NOT NULL DEFAULT 'CONTADO',
  `DiasCredito` smallint DEFAULT NULL,
  `Subtotal` decimal(18,6) NOT NULL,
  `Impuestos` decimal(18,6) NOT NULL,
  `TotalVenta` decimal(18,6) NOT NULL,
  `EstadoVenta` enum('EMITIDO','ANULADO') NOT NULL DEFAULT 'EMITIDO',
  PRIMARY KEY (`IDVenta`),
  UNIQUE KEY `TipoCompId` (`TipoCompId`,`Serie`,`Numero`),
  KEY `IDCliente` (`IDCliente`),
  KEY `IDUsuario` (`IDUsuario`),
  KEY `MonedaId` (`MonedaId`),
  CONSTRAINT `ventas_ibfk_1` FOREIGN KEY (`IDCliente`) REFERENCES `clientes` (`IDCliente`) ON UPDATE CASCADE,
  CONSTRAINT `ventas_ibfk_2` FOREIGN KEY (`IDUsuario`) REFERENCES `usuarios` (`IDUsuario`) ON UPDATE CASCADE,
  CONSTRAINT `ventas_ibfk_3` FOREIGN KEY (`TipoCompId`) REFERENCES `tipocomprobante` (`Id`) ON UPDATE CASCADE,
  CONSTRAINT `ventas_ibfk_4` FOREIGN KEY (`MonedaId`) REFERENCES `moneda` (`Id`) ON UPDATE CASCADE,
  CONSTRAINT `ventas_chk_1` CHECK (((`Subtotal` >= 0) and (`Impuestos` >= 0) and (`TotalVenta` >= 0)))
) ENGINE=InnoDB AUTO_INCREMENT=32 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ventas`
--

LOCK TABLES `ventas` WRITE;
/*!40000 ALTER TABLE `ventas` DISABLE KEYS */;
INSERT INTO `ventas` VALUES (1,'2025-10-03 01:33:38',1,NULL,2,'B001','00000001',1,'CONTADO',NULL,8.000000,1.440000,9.440000,'EMITIDO'),(13,'2025-12-01 16:18:00',1,NULL,2,'B001','00000002',1,'CONTADO',NULL,7.796610,1.403390,9.200000,'EMITIDO'),(14,'2025-12-01 16:18:43',1,NULL,2,'B001','00000003',1,'CONTADO',NULL,16.610169,2.989831,19.600000,'EMITIDO'),(15,'2025-12-01 21:33:27',1,NULL,2,'B001','00000004',1,'CONTADO',NULL,27.940678,5.029322,32.970000,'EMITIDO'),(16,'2025-12-02 00:28:59',1,NULL,2,'B001','00000005',1,'CONTADO',NULL,15.927966,2.867034,18.795000,'EMITIDO'),(17,'2025-12-02 00:50:50',1,NULL,2,'B001','00000006',1,'CONTADO',NULL,38.529661,6.935339,45.465000,'EMITIDO'),(18,'2025-12-02 00:51:44',1,NULL,2,'B001','00000007',1,'CONTADO',NULL,4.152542,0.747458,4.900000,'EMITIDO'),(19,'2025-12-02 00:53:54',1,NULL,2,'B001','00000008',1,'CONTADO',NULL,8.305085,1.494915,9.800000,'EMITIDO'),(20,'2025-12-02 01:24:30',1,NULL,2,'B001','00000009',1,'CONTADO',NULL,7.796610,1.403390,9.200000,'EMITIDO'),(21,'2025-12-02 01:29:05',1,NULL,2,'B001','00000010',1,'CONTADO',NULL,2.847458,0.512542,3.360000,'EMITIDO'),(22,'2025-12-02 01:34:31',1,NULL,2,'B001','00000011',1,'CONTADO',NULL,8.453390,1.521610,9.975000,'EMITIDO'),(23,'2025-12-02 02:47:46',1,NULL,2,'B001','00000012',1,'CONTADO',NULL,36.216102,6.518898,42.735000,'EMITIDO'),(24,'2025-12-02 03:10:01',1,NULL,2,'B001','00000013',1,'CONTADO',NULL,47.250000,8.505000,55.755000,'EMITIDO'),(25,'2025-12-02 19:52:06',1,NULL,2,'B001','00000014',1,'CONTADO',NULL,19.487288,3.507712,22.995000,'EMITIDO'),(26,'2025-12-02 20:29:49',1,NULL,2,'B001','00000015',1,'CONTADO',NULL,47.338983,8.521017,55.860000,'EMITIDO'),(27,'2025-12-07 13:38:13',1,NULL,2,'B001','00000016',1,'CONTADO',NULL,23.135593,4.164407,27.300000,'EMITIDO'),(28,'2026-07-25 17:54:01',1,NULL,2,'B001','00000017',1,'CONTADO',NULL,31.101695,5.598305,36.700000,'EMITIDO'),(29,'2026-11-16 20:27:23',1,NULL,2,'B001','00000018',1,'CONTADO',NULL,15.169492,2.730508,17.900000,'EMITIDO'),(30,'2026-11-16 20:46:00',1,NULL,2,'B001','00000019',1,'CONTADO',NULL,21.355932,3.844068,25.200000,'EMITIDO'),(31,'2026-11-16 21:39:33',1,NULL,2,'B001','00000020',1,'CONTADO',NULL,18.775424,3.379576,22.155000,'EMITIDO');
/*!40000 ALTER TABLE `ventas` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-07 17:38:31
