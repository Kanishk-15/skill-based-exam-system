CREATE DATABASE  IF NOT EXISTS `online_exam_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `online_exam_db`;
-- MySQL dump 10.13  Distrib 8.0.45, for Win64 (x86_64)
--
-- Host: localhost    Database: online_exam_db
-- ------------------------------------------------------
-- Server version	8.0.45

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
-- Table structure for table `admins`
--

DROP TABLE IF EXISTS `admins`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `admins` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `admins`
--

LOCK TABLES `admins` WRITE;
/*!40000 ALTER TABLE `admins` DISABLE KEYS */;
INSERT INTO `admins` VALUES (1,'admin','admin123'),(2,'admin1','ab3713');
/*!40000 ALTER TABLE `admins` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cheating_log`
--

DROP TABLE IF EXISTS `cheating_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cheating_log` (
  `id` int NOT NULL AUTO_INCREMENT,
  `reg_no` varchar(20) DEFAULT NULL,
  `event_type` varchar(50) DEFAULT NULL,
  `event_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cheating_log`
--

LOCK TABLES `cheating_log` WRITE;
/*!40000 ALTER TABLE `cheating_log` DISABLE KEYS */;
INSERT INTO `cheating_log` VALUES (1,'unknown','Mobile Usage','2026-03-29 19:11:16'),(2,'unknown','Mobile Usage','2026-03-29 19:11:27'),(3,'unknown','Mobile Usage','2026-03-29 19:14:30'),(4,'unknown','Mobile Usage','2026-03-29 19:14:33'),(5,'unknown','Mobile Usage','2026-03-29 19:14:33'),(6,'unknown','Mobile Usage','2026-03-29 19:14:34'),(7,'unknown','Mobile Usage','2026-03-29 19:14:36'),(8,'unknown','Mobile Usage','2026-03-29 19:22:30'),(9,'1001','Mobile Usage','2026-03-29 19:38:46'),(10,'1001','Mobile Usage','2026-03-29 19:38:48'),(11,'1001','Mobile Usage','2026-04-11 10:06:40'),(12,'1001','Mobile Usage','2026-04-11 10:06:57'),(13,'1001','Mobile Usage','2026-04-11 11:18:20'),(14,'1001','Mobile Usage','2026-04-11 11:18:25'),(15,'1001','Mobile Usage','2026-04-11 11:18:30'),(16,'1001','Mobile Usage','2026-04-11 12:06:05'),(17,'1001','Mobile Usage','2026-04-11 12:06:13'),(18,'1001','Mobile Usage','2026-04-11 12:06:40'),(19,'1001','Mobile Usage','2026-04-11 12:06:59');
/*!40000 ALTER TABLE `cheating_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `exam_results`
--

DROP TABLE IF EXISTS `exam_results`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `exam_results` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `reg_no` varchar(255) NOT NULL,
  `aptitude_score` int DEFAULT '0',
  `technical_score` int DEFAULT '0',
  `analytical_skill` int DEFAULT '0',
  `exam_date` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `confidence` double NOT NULL,
  `performance` varchar(255) DEFAULT NULL,
  `strong_area` varchar(255) DEFAULT NULL,
  `total_score` int NOT NULL,
  `weak_area` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `exam_results`
--

LOCK TABLES `exam_results` WRITE;
/*!40000 ALTER TABLE `exam_results` DISABLE KEYS */;
INSERT INTO `exam_results` VALUES (1,'1001',0,0,0,'2026-03-28 21:06:52',100,'Poor','Aptitude',0,'Aptitude'),(2,'1001',0,1,1,'2026-04-11 11:18:34',100,'Poor','Aptitude',0,'Aptitude'),(3,'1001',0,0,0,'2026-04-11 12:06:12',100,'Poor','Aptitude',0,'Aptitude'),(4,'1001',3,7,6,'2026-04-15 20:31:14',100,'Poor','Aptitude',0,'Aptitude'),(5,'1001',2,8,7,'2026-04-15 20:32:57',100,'Poor','Aptitude',0,'Aptitude');
/*!40000 ALTER TABLE `exam_results` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `questions`
--

DROP TABLE IF EXISTS `questions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `questions` (
  `id` int NOT NULL AUTO_INCREMENT,
  `text` text NOT NULL,
  `option_a` varchar(255) NOT NULL,
  `option_b` varchar(255) NOT NULL,
  `option_c` varchar(255) NOT NULL,
  `option_d` varchar(255) NOT NULL,
  `category` varchar(255) NOT NULL,
  `correct_answer` varchar(255) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=32 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `questions`
--

LOCK TABLES `questions` WRITE;
/*!40000 ALTER TABLE `questions` DISABLE KEYS */;
INSERT INTO `questions` VALUES (1,'A person crosses a 600m long street in 5 minutes. What is his speed in km/hr?','7.2','8.4','10','3.6','Aptitude','7.2'),(2,'If 20% of a = b, then b% of 20 is the same as:','4% of a','5% of a','20% of a','None','Aptitude','4% of a'),(3,'What is the average of first five multiples of 3?','9','12','15','21','Aptitude','9'),(4,'A fruit seller had some apples. He sells 40% apples and still has 420 apples. How many apples had he?','600','700','725','800','Aptitude','700'),(5,'The ratio between the speeds of two trains is 7:8. If the second train runs 400 km in 4 hours, what is speed of first?','70 km/hr','75 km/hr','84 km/hr','87.5 km/hr','Aptitude','87.5 km/hr'),(6,'The sum of ages of 5 children born at intervals of 3 years each is 50 years. What is the age of the youngest child?','4','8','10','None','Aptitude','4'),(7,'A can do a work in 15 days and B in 20 days. If they work on it together for 4 days, then the fraction of the work that is left is:','1/4','1/10','7/15','8/15','Aptitude','8/15'),(8,'The cost price of 20 articles is the same as the selling price of x articles. If the profit is 25%, then the value of x is:','15','16','18','25','Aptitude','16'),(9,'In a throw of a coin, the probability of getting a head is:','1','1/2','1/4','0','Aptitude','1/2'),(10,'A train running at the speed of 60 km/hr crosses a pole in 9 seconds. What is the length of the train?','120m','180m','150m','324m','Aptitude','150m'),(11,'Which of these is not a feature of Java?','Platform Independent','Object Oriented','Pointers','Multi-threaded','Technical','Pointers'),(12,'What is the size of int variable in Java?','8 bit','16 bit','32 bit','64 bit','Technical','32 bit'),(13,'Which keyword is used to prevent any method from being overridden?','static','final','abstract','private','Technical','final'),(14,'Which of these is used to handle exceptions in Java?','try-catch','check-error','if-else','break','Technical','try-catch'),(15,'What is the default value of an object reference in Java?','0','false','null','undefined','Technical','null'),(16,'Which class is the superclass of every class in Java?','String','Object','Main','System','Technical','Object'),(17,'Which of these is not an access modifier?','public','private','protected','internal','Technical','internal'),(18,'In Java, which method is used to find the length of a string?','length()','size()','len()','index()','Technical','length()'),(19,'Which operator is used to create an object in Java?','class','new','create','alloc','Technical','new'),(20,'Which method of the Thread class is used to pause execution for a specified time?','stop()','wait()','sleep()','yield()','Technical','sleep()'),(21,'If ROPE is coded as 1234 and CHAIR is 56789, what is the code for CRAPE?','59134','58134','57234','59734','Analytical','58134'),(22,'Pointing to a photograph, a man said, \"I have no brother or sister but that man\'s father is my father\'s son.\" Whose photograph was it?','His own','His son','His father','His nephew','Analytical','His son'),(23,'Find the odd one out:','January','May','July','November','Analytical','November'),(24,'If A is to the South of B and C is to the East of B, in what direction is A with respect to C?','North-East','North-West','South-East','South-West','Analytical','South-West'),(25,'Statement: All mangoes are golden in color. No golden-colored things are cheap. Conclusion: All mangoes are cheap.','True','False','Maybe','None','Analytical','False'),(26,'Look at this series: 7, 10, 8, 11, 9, 12, ... What number should come next?','7','10','12','13','Analytical','10'),(27,'If \"Book\" is called \"Watch\", \"Watch\" is called \"Bag\", \"Bag\" is called \"Pen\", what is used to tell time?','Book','Watch','Bag','Pen','Analytical','Bag'),(28,'A, B, C, D and E are sitting on a bench. A is next to B, C is next to D. D is not sitting with E. If A is second from the left, who is at the center?','A','B','C','D','Analytical','B'),(29,'Which word does NOT belong with the others?','Tyre','Steering Wheel','Engine','Car','Analytical','Car'),(30,'Look at this series: 21, 9, 21, 11, 21, 13, 21, ... What number should come next?','14','15','21','23','Analytical','15');
/*!40000 ALTER TABLE `questions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` int NOT NULL AUTO_INCREMENT,
  `reg_no` varchar(255) NOT NULL,
  `full_name` varchar(255) NOT NULL,
  `email` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `reg_no` (`reg_no`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'1001','Test Student','student@exam.com','1234');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-04-16  2:28:10
