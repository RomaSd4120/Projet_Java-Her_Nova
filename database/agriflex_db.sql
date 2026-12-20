--
-- Base de données : `agriflex_db`
--

-- --------------------------------------------------------

--
-- Structure de la table `affectation`
--

DROP TABLE IF EXISTS `affectation`;
CREATE TABLE `affectation` (
  `id_affectation` int(11) NOT NULL,
  `id_candidat` int(11) NOT NULL,
  `id_mission` int(11) NOT NULL,
  `date_proposition` date DEFAULT NULL,
  `statut` varchar(30) DEFAULT 'PROPOSEE'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `affectation`
--

INSERT INTO `affectation` (`id_affectation`, `id_candidat`, `id_mission`, `date_proposition`, `statut`) VALUES
(1, 6, 5, '2026-12-13', 'PROPOSEE'),
(2, 8, 5, '2026-12-13', 'PROPOSEE'),
(3, 9, 5, '2026-12-13', 'PROPOSEE'),
(4, 10, 5, '2026-12-13', 'PROPOSEE'),
(5, 11, 5, '2026-12-13', 'PROPOSEE'),
(6, 4, 5, '2026-12-13', 'PROPOSEE'),
(27, 28, 17, '2026-12-15', 'Refusée'),
(28, 26, 17, '2026-12-15', 'PROPOSEE'),
(29, 30, 17, '2026-12-15', 'PROPOSEE'),
(30, 24, 17, '2026-12-15', 'PROPOSEE'),
(31, 31, 17, '2026-12-15', 'PROPOSEE'),
(32, 28, 19, '2026-12-15', 'PROPOSEE'),
(33, 1, 19, '2026-12-15', 'PROPOSEE'),
(34, 6, 19, '2026-12-15', 'PROPOSEE'),
(35, 26, 19, '2026-12-15', 'PROPOSEE'),
(36, 31, 19, '2026-12-15', 'PROPOSEE'),
(37, 25, 5, '2026-12-16', 'PROPOSEE'),
(57, 28, 17, NULL, 'Refusée'),
(58, 6, 17, NULL, 'PROPOSEE'),
(59, 26, 17, NULL, 'PROPOSEE'),
(60, 30, 17, NULL, 'PROPOSEE'),
(61, 24, 17, NULL, 'PROPOSEE'),
(62, 31, 17, NULL, 'PROPOSEE'),
(63, 4, 17, NULL, 'PROPOSEE'),
(64, 8, 17, NULL, 'PROPOSEE'),
(65, 9, 17, NULL, 'PROPOSEE'),
(66, 10, 17, NULL, 'PROPOSEE'),
(67, 11, 17, NULL, 'PROPOSEE'),
(68, 13, 17, NULL, 'PROPOSEE'),
(69, 15, 17, NULL, 'PROPOSEE'),
(70, 17, 17, NULL, 'PROPOSEE'),
(71, 18, 17, NULL, 'PROPOSEE'),
(72, 19, 17, NULL, 'PROPOSEE'),
(73, 20, 17, NULL, 'PROPOSEE'),
(74, 21, 17, NULL, 'PROPOSEE'),
(75, 22, 17, NULL, 'PROPOSEE'),
(76, 27, 17, NULL, 'PROPOSEE'),
(77, 28, 12, '2026-12-16', 'Refusée'),
(78, 6, 12, '2026-12-16', 'PROPOSEE'),
(79, 26, 12, '2026-12-16', 'PROPOSEE'),
(80, 30, 12, '2026-12-16', 'PROPOSEE'),
(81, 31, 12, '2026-12-16', 'PROPOSEE'),
(82, 1, 12, '2026-12-16', 'PROPOSEE'),
(83, 1, 5, '2026-12-16', 'PROPOSEE'),
(84, 6, 5, NULL, 'PROPOSEE'),
(85, 24, 5, NULL, 'PROPOSEE'),
(86, 25, 5, NULL, 'PROPOSEE'),
(87, 26, 5, NULL, 'PROPOSEE'),
(88, 28, 5, NULL, 'Refusée'),
(89, 30, 5, NULL, 'PROPOSEE'),
(90, 31, 5, NULL, 'PROPOSEE'),
(91, 4, 5, NULL, 'PROPOSEE'),
(92, 8, 5, NULL, 'PROPOSEE'),
(93, 9, 5, NULL, 'PROPOSEE'),
(94, 10, 5, NULL, 'PROPOSEE'),
(95, 11, 5, NULL, 'PROPOSEE'),
(96, 13, 5, NULL, 'PROPOSEE'),
(97, 15, 5, NULL, 'PROPOSEE'),
(98, 17, 5, NULL, 'PROPOSEE'),
(99, 18, 5, NULL, 'PROPOSEE'),
(100, 19, 5, NULL, 'PROPOSEE'),
(101, 20, 5, NULL, 'PROPOSEE'),
(102, 21, 5, NULL, 'PROPOSEE'),
(103, 22, 5, NULL, 'PROPOSEE'),
(104, 27, 5, NULL, 'PROPOSEE'),
(105, 33, 24, '2026-12-16', 'Acceptée'),
(106, 38, 24, '2026-12-16', 'PROPOSEE'),
(107, 42, 24, '2026-12-16', 'Refusée'),
(108, 38, 28, NULL, 'PROPOSEE'),
(109, 42, 28, '2026-12-16', 'PROPOSEE'),
(110, 46, 28, '2026-12-16', 'PROPOSEE'),
(111, 1, 28, NULL, 'PROPOSEE'),
(112, 24, 28, NULL, 'PROPOSEE'),
(113, 25, 28, NULL, 'PROPOSEE'),
(114, 30, 28, NULL, 'PROPOSEE'),
(115, 31, 28, NULL, 'PROPOSEE'),
(116, 6, 28, NULL, 'PROPOSEE'),
(117, 26, 28, NULL, 'PROPOSEE'),
(118, 4, 28, NULL, 'PROPOSEE'),
(119, 8, 28, NULL, 'PROPOSEE'),
(120, 9, 28, NULL, 'PROPOSEE'),
(121, 10, 28, NULL, 'PROPOSEE'),
(122, 11, 28, NULL, 'PROPOSEE'),
(123, 13, 28, NULL, 'PROPOSEE'),
(124, 15, 28, NULL, 'PROPOSEE'),
(125, 17, 28, NULL, 'PROPOSEE'),
(126, 18, 28, NULL, 'PROPOSEE'),
(127, 19, 28, NULL, 'PROPOSEE'),
(128, 20, 28, NULL, 'PROPOSEE'),
(129, 21, 28, NULL, 'PROPOSEE'),
(130, 22, 28, NULL, 'PROPOSEE'),
(131, 27, 28, NULL, 'PROPOSEE'),
(132, 50, 29, '2026-12-20', 'PROPOSEE'),
(133, 52, 29, '2026-12-20', 'PROPOSEE'),
(134, 53, 29, '2026-12-20', 'PROPOSEE'),
(135, 28, 29, '2026-12-20', 'Refusée'),
(136, 33, 29, '2026-12-20', 'PROPOSEE'),
(137, 38, 29, '2026-12-20', 'PROPOSEE'),
(138, 46, 29, '2026-12-20', 'PROPOSEE'),
(139, 26, 29, NULL, 'PROPOSEE'),
(140, 42, 29, '2026-12-20', 'PROPOSEE'),
(141, 1, 29, NULL, 'PROPOSEE'),
(142, 25, 29, '2026-12-20', 'PROPOSEE'),
(143, 30, 29, NULL, 'PROPOSEE'),
(144, 31, 29, NULL, 'PROPOSEE'),
(145, 6, 29, NULL, 'PROPOSEE'),
(146, 24, 29, '2026-12-20', 'PROPOSEE'),
(147, 4, 29, '2026-12-20', 'PROPOSEE'),
(148, 8, 29, '2026-12-20', 'PROPOSEE'),
(149, 9, 29, '2026-12-20', 'PROPOSEE'),
(150, 10, 29, '2026-12-20', 'PROPOSEE'),
(151, 11, 29, '2026-12-20', 'PROPOSEE'),
(152, 13, 29, '2026-12-20', 'PROPOSEE'),
(153, 15, 29, '2026-12-20', 'PROPOSEE'),
(154, 17, 29, '2026-12-20', 'PROPOSEE'),
(155, 18, 29, '2026-12-20', 'PROPOSEE'),
(156, 19, 29, '2026-12-20', 'PROPOSEE'),
(157, 20, 29, '2026-12-20', 'PROPOSEE'),
(158, 21, 29, '2026-12-20', 'PROPOSEE'),
(159, 22, 29, '2026-12-20', 'PROPOSEE'),
(160, 27, 29, '2026-12-20', 'PROPOSEE'),
(161, 51, 29, '2026-12-20', 'PROPOSEE'),
(162, 28, 31, '2026-12-20', 'PROPOSEE'),
(163, 30, 31, NULL, 'PROPOSEE'),
(164, 33, 31, NULL, 'PROPOSEE'),
(165, 38, 31, NULL, 'PROPOSEE'),
(166, 42, 31, NULL, 'PROPOSEE'),
(167, 46, 31, NULL, 'PROPOSEE'),
(168, 50, 31, NULL, 'PROPOSEE'),
(169, 52, 31, NULL, 'PROPOSEE'),
(170, 53, 31, NULL, 'PROPOSEE'),
(171, 54, 31, '2026-12-20', 'PROPOSEE'),
(172, 6, 31, NULL, 'PROPOSEE'),
(173, 24, 31, NULL, 'PROPOSEE'),
(174, 25, 31, NULL, 'PROPOSEE'),
(175, 26, 31, NULL, 'PROPOSEE'),
(176, 55, 31, '2026-12-20', 'PROPOSEE'),
(177, 1, 31, NULL, 'PROPOSEE'),
(178, 31, 31, NULL, 'PROPOSEE'),
(179, 4, 31, NULL, 'PROPOSEE'),
(180, 8, 31, NULL, 'PROPOSEE'),
(181, 9, 31, NULL, 'PROPOSEE'),
(182, 10, 31, NULL, 'PROPOSEE'),
(183, 11, 31, NULL, 'PROPOSEE'),
(184, 13, 31, NULL, 'PROPOSEE'),
(185, 15, 31, NULL, 'PROPOSEE'),
(186, 17, 31, NULL, 'PROPOSEE'),
(187, 18, 31, NULL, 'PROPOSEE'),
(188, 19, 31, NULL, 'PROPOSEE'),
(189, 20, 31, NULL, 'PROPOSEE'),
(190, 21, 31, NULL, 'PROPOSEE'),
(191, 22, 31, NULL, 'PROPOSEE'),
(192, 27, 31, NULL, 'PROPOSEE'),
(193, 51, 31, NULL, 'PROPOSEE'),
(194, 28, 32, NULL, 'PROPOSEE'),
(195, 30, 32, NULL, 'PROPOSEE'),
(196, 33, 32, NULL, 'PROPOSEE'),
(197, 38, 32, NULL, 'PROPOSEE'),
(198, 42, 32, NULL, 'PROPOSEE'),
(199, 46, 32, NULL, 'PROPOSEE'),
(200, 50, 32, NULL, 'PROPOSEE'),
(201, 52, 32, NULL, 'PROPOSEE'),
(202, 53, 32, NULL, 'PROPOSEE'),
(203, 54, 32, NULL, 'PROPOSEE'),
(204, 6, 32, NULL, 'PROPOSEE'),
(205, 24, 32, NULL, 'PROPOSEE'),
(206, 25, 32, NULL, 'PROPOSEE'),
(207, 26, 32, NULL, 'PROPOSEE'),
(208, 55, 32, NULL, 'PROPOSEE'),
(209, 1, 32, NULL, 'PROPOSEE'),
(210, 31, 32, NULL, 'PROPOSEE'),
(211, 4, 32, NULL, 'PROPOSEE'),
(212, 8, 32, NULL, 'PROPOSEE'),
(213, 9, 32, NULL, 'PROPOSEE'),
(214, 10, 32, NULL, 'PROPOSEE'),
(215, 11, 32, NULL, 'PROPOSEE'),
(216, 13, 32, NULL, 'PROPOSEE'),
(217, 15, 32, NULL, 'PROPOSEE'),
(218, 17, 32, NULL, 'PROPOSEE'),
(219, 18, 32, NULL, 'PROPOSEE'),
(220, 19, 32, NULL, 'PROPOSEE'),
(221, 20, 32, NULL, 'PROPOSEE'),
(222, 21, 32, NULL, 'PROPOSEE'),
(223, 22, 32, NULL, 'PROPOSEE'),
(224, 27, 32, NULL, 'PROPOSEE'),
(225, 51, 32, NULL, 'PROPOSEE');

-- --------------------------------------------------------

--
-- Structure de la table `catalogue_competence`
--

DROP TABLE IF EXISTS `catalogue_competence`;
CREATE TABLE `catalogue_competence` (
  `id` int(11) NOT NULL,
  `nom_competence` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `catalogue_competence`
--

INSERT INTO `catalogue_competence` (`id`, `nom_competence`) VALUES
(10, 'Conduite de tracteur'),
(55, 'Cueillette des agrumes'),
(49, 'Culture maraîchère'),
(18, 'Goutte a goutte'),
(64, 'RAAI'),
(11, 'Récolte de tomates'),
(34, 'Semis et Plantation'),
(29, 'Système d\'irrigation'),
(9, 'Taille et Entretien'),
(14, 'Travaux en pépinière'),
(60, 'ZBIR');

-- --------------------------------------------------------

--
-- Structure de la table `code_otp`
--

DROP TABLE IF EXISTS `code_otp`;
CREATE TABLE `code_otp` (
  `id_otp` int(11) NOT NULL,
  `telephone` varchar(20) NOT NULL,
  `code` varchar(10) NOT NULL,
  `date_expiration` datetime NOT NULL,
  `est_utilise` tinyint(1) DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `code_otp`
--

INSERT INTO `code_otp` (`id_otp`, `telephone`, `code`, `date_expiration`, `est_utilise`) VALUES
(1, '0612345678', '7834', '2026-12-12 19:53:14', 1),
(2, '0612345678', '4196', '2026-12-12 20:05:26', 1),
(3, '0612345678', '9560', '2026-12-12 20:41:37', 1),
(4, '0612345678', '7107', '2026-12-12 23:13:33', 1),
(5, '0612345678', '5317', '2026-12-12 23:31:54', 1),
(6, '0612345678', '7761', '2026-12-12 23:37:20', 1),
(7, '0612345678', '1669', '2026-12-12 23:51:49', 1),
(8, '0612345678', '9125', '2026-12-13 00:19:55', 1),
(9, '0412345800', '8498', '2026-12-13 01:16:22', 0),
(10, '0612345678', '3305', '2026-12-13 06:34:58', 1),
(11, '0612345678', '6919', '2026-12-16 00:44:25', 1),
(12, '0612345678', '8903', '2026-12-16 12:06:09', 1),
(13, '0612345678', '9695', '2026-12-16 12:15:29', 1),
(14, '0612345678', '2028', '2026-12-16 12:16:42', 1),
(15, '0612345678', '6764', '2026-12-16 12:16:55', 1),
(16, '0612345678', '1244', '2026-12-16 13:40:06', 1),
(17, '0612345678', '3540', '2026-12-16 13:40:18', 1),
(18, '0612345678', '8859', '2026-12-16 13:40:26', 1),
(19, '0612345678', '5430', '2026-12-16 14:39:09', 1),
(20, '0612345678', '2658', '2026-12-16 14:40:09', 1),
(21, '0612345678', '1839', '2026-12-16 14:41:06', 1),
(22, '0612345678', '5698', '2026-12-16 15:16:55', 1),
(23, '0612345678', '9267', '2026-12-16 15:17:12', 1),
(24, '0612345678', '9510', '2026-12-16 15:17:27', 1);

-- --------------------------------------------------------

--
-- Structure de la table `competence`
--

DROP TABLE IF EXISTS `competence`;
CREATE TABLE `competence` (
  `id_competence` int(11) NOT NULL,
  `nom_competence` varchar(100) NOT NULL,
  `description` text DEFAULT NULL,
  `id_travailleur` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `competence`
--

INSERT INTO `competence` (`id_competence`, `nom_competence`, `description`, `id_travailleur`) VALUES
(5, '✂ Taille et Entretien', 'Arbres fruitiers & vignes', 6),
(7, '🍅 Récolte de tomates', 'Serres & plein champ', 6),
(8, '🚜 Conduite de tracteur', 'Labour & transport', 6),
(15, '🍅 Récolte de tomates', 'Serres & plein champ', 24),
(17, '🚜 Conduite de tracteur', 'Labour & transport', 24),
(20, '🫑 Culture maraîchère', 'Récolte légumes et plein champ', 24),
(21, '🍅 Récolte de tomates', 'Serres & plein champ', 25),
(22, '🍊 Cueillette des agrumes', 'Oranges, clémentines...', 25),
(23, '🌿 Travaux en pépinière', 'Production et soin des plants', 25),
(25, '🍅 Récolte de tomates', 'Serres & plein champ', 26),
(26, '🚜 Conduite de tracteur', 'Labour & transport', 26),
(27, '✂ Taille et Entretien', 'Arbres fruitiers & vignes', 26),
(29, '🌱 Semis et Plantation', 'Maraîchage & pépinière', 26),
(30, '🌿 Travaux en pépinière', 'Production et soin des plants', 26),
(32, '✂ Taille et Entretien', 'Arbres fruitiers & vignes', 28),
(33, '🚜 Conduite de tracteur', 'Labour & transport', 28),
(34, '💧 Système d\'irrigation', 'Goutte-à-goutte', 28),
(35, '🌱 Semis et Plantation', 'Maraîchage & pépinière', 28),
(37, '🫑 Culture maraîchère', 'Récolte légumes et plein champ', 28),
(40, '🍅 Récolte de tomates', 'Serres & plein champ', 30),
(41, '🚜 Conduite de tracteur', 'Labour & transport', 30),
(42, '🫑 Culture maraîchère', 'Récolte légumes et plein champ', 30),
(43, '🌿 Travaux en pépinière', 'Production et soin des plants', 30),
(44, '🌾 goutte a goutte', 'Saisie manuelle', 30),
(46, '🌾 Goutte a goutte', 'Saisie manuelle', 28),
(53, '🍅 Récolte de tomates', 'Serres & plein champ', 31),
(55, '✂ Taille et Entretien', 'Arbres fruitiers & vignes', 31),
(56, '🫑 Culture maraîchère', 'Récolte légumes et plein champ', 31),
(57, '🌾 ZBIR', 'Saisie manuelle', 31),
(58, '🍊 Cueillette des agrumes', 'Oranges, clémentines...', 28),
(59, '🌿 Travaux en pépinière', 'Production et soin des plants', 28),
(60, '🍅 Récolte de tomates', 'Serres & plein champ', 28),
(62, '🍅 Récolte de tomates', 'Serres & plein champ', 33),
(63, '🚜 Conduite de tracteur', 'Labour & transport', 33),
(64, '✂ Taille & Entretien', 'Arbres fruitiers & vignes', 33),
(65, '🌿 Travaux en pépinière', 'Production et soin des plants', 33),
(66, '🍊 Cueillette des agrumes', 'Oranges, clémentines...', 33),
(67, '💧 Système d\'irrigation', 'Goutte-à-goutte', 33),
(68, '🌱 Semis & Plantation', 'Maraîchage & pépinière', 33),
(69, '🫑 Culture maraîchère', 'Récolte légumes et plein champ', 33),
(70, '🌾 Greffer', 'Saisie manuelle', 33),
(71, '🌱 Semis & Plantation', 'Maraîchage & pépinière', 33),
(76, '🍅 Récolte de tomates', 'Serres & plein champ', 38),
(77, '🚜 Conduite de tracteur', 'Labour & transport', 38),
(78, '✂ Taille & Entretien', 'Arbres fruitiers & vignes', 38),
(79, '🌿 Travaux en pépinière', 'Production et soin des plants', 38),
(80, '🍊 Cueillette des agrumes', 'Oranges, clémentines...', 38),
(81, '💧 Système d\'irrigation', 'Goutte-à-goutte', 38),
(82, '🌱 Semis & Plantation', 'Maraîchage & pépinière', 38),
(83, '🫑 Culture maraîchère', 'Récolte légumes et plein champ', 38),
(87, '🍅 Récolte de tomates', 'Serres & plein champ', 42),
(88, '🚜 Conduite de tracteur', 'Labour & transport', 42),
(89, '🍊 Cueillette des agrumes', 'Oranges, clémentines...', 42),
(90, '💧 Système d\'irrigation', 'Goutte-à-goutte', 42),
(91, '✂ Taille & Entretien', 'Arbres fruitiers & vignes', 42),
(92, '🌿 Travaux en pépinière', 'Production et soin des plants', 42),
(93, '🫑 Culture maraîchère', 'Récolte légumes et plein champ', 42),
(97, '🍅 Récolte de tomates', 'Serres & plein champ', 46),
(98, '🍊 Cueillette des agrumes', 'Oranges, clémentines...', 46),
(99, '💧 Système d\'irrigation', 'Goutte-à-goutte', 46),
(100, '🚜 Conduite de tracteur', 'Labour & transport', 46),
(101, '✂ Taille & Entretien', 'Arbres fruitiers & vignes', 46),
(102, '🌱 Semis & Plantation', 'Maraîchage & pépinière', 46),
(103, '🌿 Travaux en pépinière', 'Production et soin des plants', 46),
(104, '🫑 Culture maraîchère', 'Récolte légumes et plein champ', 46),
(108, '🍅 Récolte de tomates', 'Serres & plein champ', 50),
(109, '🍊 Cueillette des agrumes', 'Oranges, clémentines...', 50),
(110, '🚜 Conduite de tracteur', 'Labour & transport', 50),
(111, '💧 Système d\'irrigation', 'Goutte-à-goutte', 50),
(112, '✂ Taille & Entretien', 'Arbres fruitiers & vignes', 50),
(113, '🌱 Semis & Plantation', 'Maraîchage & pépinière', 50),
(114, '🌿 Travaux en pépinière', 'Production et soin des plants', 50),
(115, '🫑 Culture maraîchère', 'Récolte légumes et plein champ', 50),
(116, '🌾 zbir', 'Saisie manuelle', 50),
(117, '🚜 Conduite de tracteur', 'Labour & transport', 52),
(118, '💧 Système d\'irrigation', 'Goutte-à-goutte', 52),
(119, '🍅 Récolte de tomates', 'Serres & plein champ', 52),
(120, '🍊 Cueillette des agrumes', 'Oranges, clémentines...', 52),
(121, '✂ Taille & Entretien', 'Arbres fruitiers & vignes', 52),
(122, '🌱 Semis & Plantation', 'Maraîchage & pépinière', 52),
(123, '🌿 Travaux en pépinière', 'Production et soin des plants', 52),
(124, '🫑 Culture maraîchère', 'Récolte légumes et plein champ', 52),
(125, '🌾 ZBIR', 'Saisie manuelle', 52),
(126, '🌾 RAAI', 'Saisie manuelle', 52),
(127, '🍅 Récolte de tomates', 'Serres & plein champ', 53),
(128, '🍊 Cueillette des agrumes', 'Oranges, clémentines...', 53),
(129, '🚜 Conduite de tracteur', 'Labour & transport', 53),
(130, '💧 Système d\'irrigation', 'Goutte-à-goutte', 53),
(131, '✂ Taille & Entretien', 'Arbres fruitiers & vignes', 53),
(132, '🌱 Semis & Plantation', 'Maraîchage & pépinière', 53),
(133, '🫑 Culture maraîchère', 'Récolte légumes et plein champ', 53),
(134, '🌿 Travaux en pépinière', 'Production et soin des plants', 53),
(135, '🌾 ZBIR', 'Saisie manuelle', 53),
(136, '🌾 KSSAB', 'Saisie manuelle', 53),
(137, '🍅 Récolte de tomates', 'Serres & plein champ', 54),
(138, '🚜 Conduite de tracteur', 'Labour & transport', 54),
(139, '🍊 Cueillette des agrumes', 'Oranges, clémentines...', 54),
(140, '💧 Système d\'irrigation', 'Goutte-à-goutte', 54),
(141, '✂ Taille & Entretien', 'Arbres fruitiers & vignes', 54),
(142, '🌱 Semis & Plantation', 'Maraîchage & pépinière', 54),
(143, '🫑 Culture maraîchère', 'Récolte légumes et plein champ', 54),
(144, '🌿 Travaux en pépinière', 'Production et soin des plants', 54),
(145, '🌾 GREFFER', 'Saisie manuelle', 54),
(146, '🌾 ZBIR', 'Saisie manuelle', 54),
(148, '🍊 Cueillette des agrumes', 'Oranges, clémentines...', 55),
(149, '💧 Système d\'irrigation', 'Goutte-à-goutte', 55),
(150, '🚜 Conduite de tracteur', 'Labour & transport', 55),
(151, '✂ Taille & Entretien', 'Arbres fruitiers & vignes', 55),
(152, '🌱 Semis & Plantation', 'Maraîchage & pépinière', 55),
(154, '🫑 Culture maraîchère', 'Récolte légumes et plein champ', 55),
(155, '🌾 ZBIR', 'Saisie manuelle', 55),
(156, '🌾 GREFFER', 'Saisie manuelle', 55),
(157, '🌿 Travaux en pépinière', 'Production et soin des plants', 55);

-- --------------------------------------------------------

--
-- Structure de la table `demande_conge`
--

DROP TABLE IF EXISTS `demande_conge`;
CREATE TABLE `demande_conge` (
  `id_conge` int(11) NOT NULL,
  `id_candidat` int(11) NOT NULL,
  `date_debut` date NOT NULL,
  `date_fin` date NOT NULL,
  `motif` text DEFAULT NULL,
  `statut` varchar(30) DEFAULT 'EN ATTENTE',
  `date_demande` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `demande_conge`
--

INSERT INTO `demande_conge` (`id_conge`, `id_candidat`, `date_debut`, `date_fin`, `motif`, `statut`, `date_demande`) VALUES
(1, 24, '2027-05-04', '2027-06-10', 'Maladie', 'REFUSEE', '2026-12-13 02:03:29'),
(2, 25, '2027-01-16', '2027-01-30', 'maladie', 'REFUSEE', '2026-12-13 03:11:58'),
(4, 30, '2027-01-07', '2027-01-29', 'congé de travail', 'ACCEPTEE', '2026-12-13 13:36:31'),
(5, 28, '2026-12-20', '2026-12-22', 'Rendez vous chez le doctor', 'ACCEPTEE', '2026-12-13 14:20:10'),
(6, 28, '2027-02-09', '2027-03-17', 'congé de cette année', 'REFUSEE', '2026-12-15 21:25:50'),
(7, 33, '2026-12-19', '2027-01-02', 'maladie', 'ACCEPTEE', '2026-12-16 10:34:14'),
(8, 38, '2026-12-24', '2027-01-07', 'cangé de taravail', 'EN ATTENTE', '2026-12-16 12:16:56'),
(9, 42, '2027-01-01', '2027-01-07', 'MALADIE', 'EN ATTENTE', '2026-12-16 14:02:02'),
(10, 42, '2026-12-25', '2027-01-01', 'Rendez vous chez le doctor', 'EN ATTENTE', '2026-12-16 14:08:22'),
(11, 46, '2026-12-19', '2026-12-25', 'MALADIE', 'EN ATTENTE', '2026-12-16 14:41:45'),
(12, 50, '2026-12-24', '2026-12-31', 'maladie', 'ACCEPTEE', '2026-12-17 11:59:17'),
(14, 53, '2026-12-27', '2027-01-10', 'MALADIE', 'ACCEPTEE', '2026-12-20 14:35:55'),
(16, 54, '2026-12-27', '2027-01-10', 'MALADIE', 'EN ATTENTE', '2026-12-20 15:01:35'),
(18, 55, '2027-01-10', '2027-02-07', 'MALADIR', 'REFUSEE', '2026-12-20 16:14:57'),
(19, 28, '2027-01-10', '2027-01-24', 'MALADIE', 'ACCEPTEE', '2026-12-20 16:17:11');

-- --------------------------------------------------------

--
-- Structure de la table `demande_personnel`
--

DROP TABLE IF EXISTS `demande_personnel`;
CREATE TABLE `demande_personnel` (
  `id_mission` int(11) NOT NULL,
  `id_entreprise` int(11) NOT NULL,
  `poste` varchar(100) NOT NULL,
  `description` text DEFAULT NULL,
  `nombre_travailleurs` int(11) NOT NULL,
  `lieu` varchar(100) DEFAULT NULL,
  `date_debut` date NOT NULL,
  `date_fin` date NOT NULL,
  `competence_requise` varchar(255) DEFAULT NULL,
  `statut` varchar(30) DEFAULT 'OUVERTE'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `demande_personnel`
--

INSERT INTO `demande_personnel` (`id_mission`, `id_entreprise`, `poste`, `description`, `nombre_travailleurs`, `lieu`, `date_debut`, `date_fin`, `competence_requise`, `statut`) VALUES
(5, 1, 'une travaille dur dans les regions de fes', 'dans les regions de fes', 5, 'Souss-Massa', '2026-12-20', '2026-12-27', 'Récolte de tomates', 'OUVERTE'),
(9, 1, 'travail dans des conditons', 'le deplacement est payée', 13, 'Souss-Massa', '2026-12-25', '2027-01-31', 'Conduite de tracteur, Récolte de tomates, Travaux en pépinière', 'OUVERTE'),
(12, 1, 'recoltte', 'le deplacement est payée', 6, 'Souss-Massa', '2027-02-26', '2027-03-26', 'Goutte a goutte, Récolte de tomates, Taille et Entretien', 'OUVERTE'),
(17, 1, 'Récolte et tri des agrumes (Janine / Lqit dyal l-limoun w l-ferz dyalo)', 'Récolter les fruits mûrs à la main avec précaution pour ne pas abîmer les branches ni la peau des agrumes, en utilisant les caisses plastiques dédiées.', 13, 'Souss-Massa', '2026-12-15', '2026-12-31', 'Taille et Entretien, Conduite de tracteur, Goutte a goutte', 'OUVERTE'),
(19, 1, 'recollte de fraise', 'une mission dans les regions de berkane', 10, 'Souss-Massa', '2026-12-08', '2026-12-14', 'Système d\'irrigation, Taille et Entretien', 'TERMINEE'),
(24, 1, 'nnnnn', 'nnn', 3, 'Souss-Massa', '2026-12-22', '2026-12-26', 'Récolte de tomates', 'OUVERTE'),
(26, 1, 'La taille dans des conditons dur', 'dans les regions de merzouga', 4, 'Souss-Massa', '2026-12-17', '2026-12-31', 'Récolte de tomates, Culture maraîchère, Semis et Plantation', 'OUVERTE'),
(28, 1, 'installation et suivi du systeme d iirigation', '', 2, 'Souss-Massa', '2026-12-17', '2026-12-23', 'Système d\'irrigation, Récolte de tomates, Culture maraîchère, Cueillette des agrumes', 'OUVERTE'),
(29, 1, 'RECOLTE TOMATES', 'DANS LES REGIONS DE FES', 15, 'Souss-Massa', '2027-01-10', '2027-12-31', 'Récolte de tomates, Système d\'irrigation, Semis et Plantation, Travaux en pépinière, ZBIR', 'OUVERTE'),
(30, 1, 'recolte tomates', 'travaille dan sla region de fes', 5, 'Souss-Massa', '2026-12-27', '2027-01-10', 'Conduite de tracteur, Cueillette des agrumes, Goutte a goutte, RAAI, Récolte de tomates', 'OUVERTE'),
(31, 1, 'recolte tomates', 'travaille dan sla region de fes', 5, 'Souss-Massa', '2026-12-27', '2027-01-10', 'Conduite de tracteur, Cueillette des agrumes, Goutte a goutte, Récolte de tomates', 'OUVERTE'),
(32, 1, 'recolte tomates', 'travaille dan sla region de fes', 5, 'Souss-Massa', '2026-12-27', '2027-01-10', 'Conduite de tracteur, Cueillette des agrumes, Goutte a goutte, Récolte de tomates', 'OUVERTE');

-- --------------------------------------------------------

--
-- Structure de la table `disponibilite`
--

DROP TABLE IF EXISTS `disponibilite`;
CREATE TABLE `disponibilite` (
  `id_disponibilite` int(11) NOT NULL,
  `id_travailleur` int(11) NOT NULL,
  `date_debut` date NOT NULL,
  `date_fin` date NOT NULL,
  `statut` varchar(30) DEFAULT 'DISPONIBLE'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `disponibilite`
--

INSERT INTO `disponibilite` (`id_disponibilite`, `id_travailleur`, `date_debut`, `date_fin`, `statut`) VALUES
(1, 4, '2026-12-12', '2027-03-12', 'Disponible'),
(2, 6, '2026-12-12', '2027-03-12', 'Disponible'),
(3, 13, '2026-12-12', '2027-03-12', 'Disponible'),
(4, 15, '2026-12-12', '2027-03-12', 'Disponible'),
(5, 24, '2026-12-13', '2027-03-13', 'Disponible'),
(6, 25, '2026-12-13', '2027-03-13', 'Disponible'),
(7, 26, '2026-12-13', '2027-03-13', 'Disponible'),
(8, 28, '2026-12-13', '2027-03-13', 'Disponible'),
(9, 30, '2026-12-13', '2027-03-13', 'Disponible'),
(10, 31, '2026-12-13', '2027-03-13', 'Disponible'),
(11, 33, '2026-12-16', '2027-03-16', 'Disponible'),
(12, 38, '2026-12-16', '2027-03-16', 'Disponible'),
(13, 42, '2026-12-16', '2027-03-16', 'Disponible'),
(14, 46, '2026-12-16', '2027-03-16', 'Disponible'),
(15, 50, '2026-12-17', '2027-03-17', 'Disponible'),
(16, 51, '2026-12-20', '2027-03-20', 'Disponible'),
(17, 52, '2026-12-20', '2027-03-20', 'Disponible'),
(18, 53, '2026-12-20', '2027-03-20', 'Disponible'),
(19, 54, '2026-12-20', '2027-03-20', 'Disponible'),
(20, 55, '2026-12-20', '2027-03-20', 'Disponible');

-- --------------------------------------------------------

--
-- Structure de la table `entreprise_agricole`
--

DROP TABLE IF EXISTS `entreprise_agricole`;
CREATE TABLE `entreprise_agricole` (
  `id_entreprise` int(11) NOT NULL,
  `raison_sociale` varchar(150) NOT NULL,
  `contact` varchar(100) DEFAULT NULL,
  `telephone` varchar(20) DEFAULT NULL,
  `region` varchar(100) DEFAULT NULL,
  `sites` text DEFAULT NULL,
  `statut` varchar(30) DEFAULT 'ACTIF'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `entreprise_agricole`
--

INSERT INTO `entreprise_agricole` (`id_entreprise`, `raison_sociale`, `contact`, `telephone`, `region`, `sites`, `statut`) VALUES
(1, 'Groupe KIBA - AgriFlex', 'Direction RH', '0600000000', 'Souss-Massa', NULL, 'ACTIF');

-- --------------------------------------------------------

--
-- Structure de la table `notification`
--

DROP TABLE IF EXISTS `notification`;
CREATE TABLE `notification` (
  `id_notification` int(11) NOT NULL,
  `id_candidat` int(11) NOT NULL,
  `id_mission` int(11) DEFAULT NULL,
  `canal` varchar(30) DEFAULT 'SMS',
  `message` text NOT NULL,
  `date_envoi` datetime DEFAULT current_timestamp(),
  `statut_envoi` varchar(30) DEFAULT 'ENVOYE'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `notification`
--

INSERT INTO `notification` (`id_notification`, `id_candidat`, `id_mission`, `canal`, `message`, `date_envoi`, `statut_envoi`) VALUES
(1, 6, 5, 'SMS', 'Nouvelle proposition de mission : une travaille dur dans les regions de fes à Souss-Massa', '2026-12-13 16:14:14', 'ENVOYE'),
(2, 8, 5, 'SMS', 'Nouvelle proposition de mission : une travaille dur dans les regions de fes à Souss-Massa', '2026-12-13 16:14:14', 'ENVOYE'),
(3, 9, 5, 'SMS', 'Nouvelle proposition de mission : une travaille dur dans les regions de fes à Souss-Massa', '2026-12-13 16:14:14', 'ENVOYE'),
(4, 10, 5, 'SMS', 'Nouvelle proposition de mission : une travaille dur dans les regions de fes à Souss-Massa', '2026-12-13 16:14:14', 'ENVOYE'),
(5, 11, 5, 'SMS', 'Nouvelle proposition de mission : une travaille dur dans les regions de fes à Souss-Massa', '2026-12-13 16:14:14', 'ENVOYE'),
(6, 4, 5, 'SMS', 'Nouvelle proposition de mission : une travaille dur dans les regions de fes à Souss-Massa', '2026-12-13 16:14:14', 'ENVOYE'),
(20, 1, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « dddddd » a été annulée par l\'exploitation.', '2026-12-14 21:32:37', 'NON LU'),
(21, 6, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « dddddd » a été annulée par l\'exploitation.', '2026-12-14 21:32:37', 'NON LU'),
(22, 24, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « dddddd » a été annulée par l\'exploitation.', '2026-12-14 21:32:37', 'NON LU'),
(23, 25, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « dddddd » a été annulée par l\'exploitation.', '2026-12-14 21:32:37', 'NON LU'),
(24, 26, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « dddddd » a été annulée par l\'exploitation.', '2026-12-14 21:32:37', 'NON LU'),
(25, 28, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « dddddd » a été annulée par l\'exploitation.', '2026-12-14 21:32:37', 'LUE'),
(26, 30, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « dddddd » a été annulée par l\'exploitation.', '2026-12-14 21:32:37', 'NON LU'),
(27, 6, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « TRAVAIL » a été annulée par l\'exploitation.', '2026-12-14 21:33:17', 'NON LU'),
(28, 26, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « TRAVAIL » a été annulée par l\'exploitation.', '2026-12-14 21:33:17', 'NON LU'),
(29, 28, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « TRAVAIL » a été annulée par l\'exploitation.', '2026-12-14 21:33:17', 'LUE'),
(30, 30, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « TRAVAIL » a été annulée par l\'exploitation.', '2026-12-14 21:33:17', 'NON LU'),
(31, 31, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « TRAVAIL » a été annulée par l\'exploitation.', '2026-12-14 21:33:17', 'NON LU'),
(32, 1, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « TRAVAIL » a été annulée par l\'exploitation.', '2026-12-14 21:33:17', 'NON LU'),
(38, 28, NULL, 'REPONSE CONGE', '✅ Votre demande de congé du 2026-12-20 au 2026-12-22 a été acceptée.', '2026-12-14 22:18:38', 'LUE'),
(39, 30, NULL, 'REPONSE CONGE', '✅ Votre demande de congé du 2027-01-07 au 2027-01-29 a été acceptée.', '2026-12-14 22:18:41', 'NON LU'),
(40, 24, NULL, 'REPONSE CONGE', '❌ Votre demande de congé du 2027-05-04 au 2027-06-10 a été refusée.', '2026-12-14 22:18:54', 'NON LU'),
(41, 25, NULL, 'REPONSE CONGE', '❌ Votre demande de congé du 2027-01-16 au 2027-01-30 a été refusée.', '2026-12-14 22:19:05', 'NON LU'),
(45, 28, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « BBBB » a été annulée par l\'exploitation.', '2026-12-15 22:00:06', 'LUE'),
(46, 31, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « BBBB » a été annulée par l\'exploitation.', '2026-12-15 22:00:06', 'NON LU'),
(47, 24, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « ffffff » a été annulée par l\'exploitation.', '2026-12-15 22:00:21', 'NON LU'),
(48, 26, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « ffffff » a été annulée par l\'exploitation.', '2026-12-15 22:00:21', 'NON LU'),
(49, 30, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « ffffff » a été annulée par l\'exploitation.', '2026-12-15 22:00:21', 'NON LU'),
(50, 1, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « ffffff » a été annulée par l\'exploitation.', '2026-12-15 22:00:21', 'NON LU'),
(51, 25, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « ffffff » a été annulée par l\'exploitation.', '2026-12-15 22:00:21', 'NON LU'),
(52, 28, 17, 'SMS', 'Nouvelle proposition de mission : Récolte et tri des agrumes (Janine / Lqit dyal l-limoun w l-ferz dyalo) à Souss-Massa', '2026-12-15 22:03:13', 'ENVOYE'),
(53, 26, 17, 'SMS', 'Nouvelle proposition de mission : Récolte et tri des agrumes (Janine / Lqit dyal l-limoun w l-ferz dyalo) à Souss-Massa', '2026-12-15 22:03:13', 'ENVOYE'),
(54, 30, 17, 'SMS', 'Nouvelle proposition de mission : Récolte et tri des agrumes (Janine / Lqit dyal l-limoun w l-ferz dyalo) à Souss-Massa', '2026-12-15 22:03:13', 'ENVOYE'),
(55, 24, 17, 'SMS', 'Nouvelle proposition de mission : Récolte et tri des agrumes (Janine / Lqit dyal l-limoun w l-ferz dyalo) à Souss-Massa', '2026-12-15 22:03:14', 'ENVOYE'),
(56, 31, 17, 'SMS', 'Nouvelle proposition de mission : Récolte et tri des agrumes (Janine / Lqit dyal l-limoun w l-ferz dyalo) à Souss-Massa', '2026-12-15 22:03:14', 'ENVOYE'),
(57, 28, 19, 'SMS', 'Nouvelle proposition de mission : recollte de fraise à Souss-Massa', '2026-12-15 23:30:40', 'ENVOYE'),
(58, 1, 19, 'SMS', 'Nouvelle proposition de mission : recollte de fraise à Souss-Massa', '2026-12-15 23:30:40', 'ENVOYE'),
(59, 6, 19, 'SMS', 'Nouvelle proposition de mission : recollte de fraise à Souss-Massa', '2026-12-15 23:30:40', 'ENVOYE'),
(60, 26, 19, 'SMS', 'Nouvelle proposition de mission : recollte de fraise à Souss-Massa', '2026-12-15 23:30:40', 'ENVOYE'),
(61, 31, 19, 'SMS', 'Nouvelle proposition de mission : recollte de fraise à Souss-Massa', '2026-12-15 23:30:40', 'ENVOYE'),
(62, 25, 5, 'SMS', 'Nouvelle proposition de mission : une travaille dur dans les regions de fes à Souss-Massa', '2026-12-16 00:10:34', 'ENVOYE'),
(72, 28, 12, 'SMS', 'Nouvelle proposition de mission : recoltte à Souss-Massa', '2026-12-16 00:11:05', 'ENVOYE'),
(73, 6, 12, 'SMS', 'Nouvelle proposition de mission : recoltte à Souss-Massa', '2026-12-16 00:11:05', 'ENVOYE'),
(74, 26, 12, 'SMS', 'Nouvelle proposition de mission : recoltte à Souss-Massa', '2026-12-16 00:11:05', 'ENVOYE'),
(75, 30, 12, 'SMS', 'Nouvelle proposition de mission : recoltte à Souss-Massa', '2026-12-16 00:11:05', 'ENVOYE'),
(76, 31, 12, 'SMS', 'Nouvelle proposition de mission : recoltte à Souss-Massa', '2026-12-16 00:11:05', 'ENVOYE'),
(77, 1, 12, 'SMS', 'Nouvelle proposition de mission : recoltte à Souss-Massa', '2026-12-16 00:11:05', 'ENVOYE'),
(78, 1, 5, 'SMS', 'Nouvelle proposition de mission : une travaille dur dans les regions de fes à Souss-Massa', '2026-12-16 00:12:29', 'ENVOYE'),
(79, 33, 24, 'SMS', 'Nouvelle proposition de mission : nnnnn à Souss-Massa', '2026-12-16 10:52:48', 'ENVOYE'),
(80, 33, NULL, 'REPONSE CONGE', '✅ Votre demande de congé du 2026-12-19 au 2027-01-02 a été acceptée.', '2026-12-16 10:55:35', 'NON LU'),
(81, 33, 24, 'RAPPEL AUTO', '⏰ Rappel mission : « nnnnn » à Souss-Massa commence dans 6 jours (le 2026-12-22).', '2026-12-16 10:56:10', 'LUE'),
(82, 38, 24, 'SMS', 'Nouvelle proposition de mission : nnnnn à Souss-Massa', '2026-12-16 14:06:58', 'ENVOYE'),
(83, 42, 24, 'SMS', 'Nouvelle proposition de mission : nnnnn à Souss-Massa', '2026-12-16 14:06:58', 'ENVOYE'),
(84, 42, 28, 'SMS', 'Nouvelle proposition de mission : installation et suivi du systeme d iirigation à Souss-Massa', '2026-12-16 14:57:37', 'ENVOYE'),
(85, 46, 28, 'SMS', 'Nouvelle proposition de mission : installation et suivi du systeme d iirigation à Souss-Massa', '2026-12-16 14:57:37', 'ENVOYE'),
(86, 28, 5, 'RAPPEL AUTO', '⏰ Rappel mission : « une travaille dur dans les regions de fes » à Souss-Massa commence dans 3 jours (le 2026-12-20).', '2026-12-17 12:00:04', 'LUE'),
(87, 50, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(88, 52, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(89, 53, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(90, 28, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(91, 33, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(92, 38, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(93, 46, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(94, 42, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(95, 25, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(96, 24, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(97, 4, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(98, 8, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(99, 9, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(100, 10, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(101, 11, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(102, 13, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(103, 15, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(104, 17, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(105, 18, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(106, 19, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(107, 20, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(108, 21, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(109, 22, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(110, 27, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(111, 51, 29, 'SMS', 'Nouvelle proposition de mission : RECOLTE TOMATES à Souss-Massa', '2026-12-20 14:46:15', 'ENVOYE'),
(112, 53, NULL, 'REPONSE CONGE', '✅ Votre demande de congé du 2026-12-27 au 2027-01-10 a été acceptée.', '2026-12-20 14:49:58', 'NON LU'),
(113, 50, NULL, 'REPONSE CONGE', '✅ Votre demande de congé du 2026-12-24 au 2026-12-31 a été acceptée.', '2026-12-20 14:50:04', 'NON LU'),
(114, 28, NULL, 'REPONSE CONGE', '❌ Votre demande de congé du 2027-02-09 au 2027-03-17 a été refusée.', '2026-12-20 14:50:15', 'LUE'),
(115, 6, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « travaille dans un osine » a été annulée par l\'exploitation.', '2026-12-20 16:21:14', 'NON LU'),
(116, 26, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « travaille dans un osine » a été annulée par l\'exploitation.', '2026-12-20 16:21:14', 'NON LU'),
(117, 28, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « travaille dans un osine » a été annulée par l\'exploitation.', '2026-12-20 16:21:14', 'NON LU'),
(118, 31, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « travaille dans un osine » a été annulée par l\'exploitation.', '2026-12-20 16:21:14', 'NON LU'),
(119, 4, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « travaille dans un osine » a été annulée par l\'exploitation.', '2026-12-20 16:21:14', 'NON LU'),
(120, 8, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « travaille dans un osine » a été annulée par l\'exploitation.', '2026-12-20 16:21:14', 'NON LU'),
(121, 9, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « travaille dans un osine » a été annulée par l\'exploitation.', '2026-12-20 16:21:14', 'NON LU'),
(122, 10, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « travaille dans un osine » a été annulée par l\'exploitation.', '2026-12-20 16:21:14', 'NON LU'),
(123, 11, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « travaille dans un osine » a été annulée par l\'exploitation.', '2026-12-20 16:21:14', 'NON LU'),
(124, 13, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « travaille dans un osine » a été annulée par l\'exploitation.', '2026-12-20 16:21:14', 'NON LU'),
(125, 15, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « travaille dans un osine » a été annulée par l\'exploitation.', '2026-12-20 16:21:14', 'NON LU'),
(126, 17, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « travaille dans un osine » a été annulée par l\'exploitation.', '2026-12-20 16:21:14', 'NON LU'),
(127, 18, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « travaille dans un osine » a été annulée par l\'exploitation.', '2026-12-20 16:21:14', 'NON LU'),
(128, 19, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « travaille dans un osine » a été annulée par l\'exploitation.', '2026-12-20 16:21:14', 'NON LU'),
(129, 20, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « travaille dans un osine » a été annulée par l\'exploitation.', '2026-12-20 16:21:14', 'NON LU'),
(130, 21, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « travaille dans un osine » a été annulée par l\'exploitation.', '2026-12-20 16:21:14', 'NON LU'),
(131, 22, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « travaille dans un osine » a été annulée par l\'exploitation.', '2026-12-20 16:21:14', 'NON LU'),
(132, 27, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « travaille dans un osine » a été annulée par l\'exploitation.', '2026-12-20 16:21:14', 'NON LU'),
(133, 30, NULL, 'ALERTE MISSION', '❌ Annulation : La mission « travaille dans un osine » a été annulée par l\'exploitation.', '2026-12-20 16:21:14', 'NON LU'),
(134, 28, 31, 'SMS', 'Nouvelle proposition de mission : recolte tomates à Souss-Massa', '2026-12-20 16:27:19', 'ENVOYE'),
(135, 54, 31, 'SMS', 'Nouvelle proposition de mission : recolte tomates à Souss-Massa', '2026-12-20 16:27:19', 'ENVOYE'),
(136, 55, 31, 'SMS', 'Nouvelle proposition de mission : recolte tomates à Souss-Massa', '2026-12-20 16:27:19', 'ENVOYE'),
(137, 28, NULL, 'REPONSE CONGE', '✅ Votre demande de congé du 2027-01-10 au 2027-01-24 a été acceptée.', '2026-12-20 16:34:09', 'NON LU'),
(138, 55, NULL, 'REPONSE CONGE', '❌ Votre demande de congé du 2027-01-10 au 2027-02-07 a été refusée.', '2026-12-20 16:34:13', 'NON LU');

-- --------------------------------------------------------

--
-- Structure de la table `region`
--

DROP TABLE IF EXISTS `region`;
CREATE TABLE `region` (
  `id_region` int(11) NOT NULL,
  `nom_region` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `region`
--

INSERT INTO `region` (`id_region`, `nom_region`) VALUES
(6, 'Béni Mellal-Khénifra'),
(7, 'Casablanca-Settat'),
(12, 'Dakhla-Oued Ed-Dahab'),
(9, 'Drâa-Tafilalet'),
(4, 'Fès-Meknès'),
(10, 'Guelmim-Oued Noun'),
(3, 'L\'Oriental'),
(11, 'Laâyoune-Sakia El Hamra'),
(8, 'Marrakech-Safi'),
(5, 'Rabat-Salé-Kénitra'),
(1, 'Souss-Massa'),
(2, 'Tanger-Tétouan-Al Hoceïma');

-- --------------------------------------------------------

--
-- Structure de la table `travailleur`
--

DROP TABLE IF EXISTS `travailleur`;
CREATE TABLE `travailleur` (
  `id_candidat` int(11) NOT NULL,
  `id_utilisateur` int(11) NOT NULL,
  `id_region` int(11) DEFAULT NULL,
  `competences` text DEFAULT NULL,
  `experience` text DEFAULT NULL,
  `disponibilite` varchar(50) DEFAULT 'DISPONIBLE',
  `mobilite` tinyint(1) DEFAULT 1,
  `chemin_audio` varchar(255) DEFAULT NULL,
  `logement` varchar(100) DEFAULT 'Autonome (Non requis)',
  `langues` varchar(150) DEFAULT 'Darija',
  `type_contrat_souhaite` varchar(100) DEFAULT 'Saisonnier',
  `niveau_mobilite` varchar(50) DEFAULT 'Région actuelle uniquement'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `travailleur`
--

INSERT INTO `travailleur` (`id_candidat`, `id_utilisateur`, `id_region`, `competences`, `experience`, `disponibilite`, `mobilite`, `chemin_audio`, `logement`, `langues`, `type_contrat_souhaite`, `niveau_mobilite`) VALUES
(1, 1, NULL, 'Récolte, Irrigation', '2 ans', 'DISPONIBLE', 1, NULL, 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Déplacements régionaux'),
(4, 5, 1, '', '', '1', 1, NULL, 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Déplacements régionaux'),
(6, 7, 1, '', '', '1', 1, NULL, 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Déplacements régionaux'),
(8, 9, 1, '', '', '1', 1, NULL, 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Déplacements régionaux'),
(9, 10, 1, '', '', '1', 1, NULL, 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Déplacements régionaux'),
(10, 11, 1, '', '', '1', 1, NULL, 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Déplacements régionaux'),
(11, 12, 1, '', '', '1', 1, NULL, 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Déplacements régionaux'),
(13, 14, 1, '', '', '1', 1, NULL, 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Déplacements régionaux'),
(15, 16, 1, '', '', '1', 1, NULL, 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Déplacements régionaux'),
(17, 18, 1, '', '', '1', 1, NULL, 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Déplacements régionaux'),
(18, 19, 1, '', '', '1', 1, NULL, 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Déplacements régionaux'),
(19, 20, 1, '', '', '1', 1, NULL, 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Déplacements régionaux'),
(20, 21, 1, '', '', '1', 1, NULL, 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Déplacements régionaux'),
(21, 22, 1, '', '', '1', 1, NULL, 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Déplacements régionaux'),
(22, 23, 1, '', '', '1', 1, NULL, 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Déplacements régionaux'),
(24, 25, 8, '', '', '1', 1, NULL, 'Logement familial souhaité', 'Darija', 'Saisonnier', 'Mobile sur tout le Maroc'),
(25, 26, 10, '', '', '1', 1, NULL, 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Mobile sur tout le Maroc'),
(26, 27, 11, '', '', '1', 1, NULL, 'Logement souhaité sur place', 'Darija', 'Saisonnier', 'Mobile sur tout le Maroc'),
(27, 28, 1, '', '', '1', 1, NULL, 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Déplacements régionaux'),
(28, 29, 1, '', '', '1', 1, 'audio_profils/candidat_28.wav', 'Indifférent (Sur place ou autonome)', 'Darija', 'CDD (Contrat à durée déterminée)', 'Mobile sur tout le Maroc'),
(30, 31, 1, '', '', '1', 1, NULL, 'Logement souhaité sur place', 'Darija', 'Saisonnier', 'Déplacements régionaux'),
(31, 34, 1, '', '', '1', 0, NULL, 'Logement souhaité sur place', 'Darija', 'Saisonnier', 'Région actuelle uniquement'),
(33, 38, 1, '', '', '1', 1, 'audio_profils/candidat_33.wav', 'Autonome (Non requis)', 'Darija francais', 'Saisonnier', 'Mobile sur tout le Maroc'),
(38, 43, 1, '', '', '1', 0, NULL, 'Autonome (Non requis)', 'Darija Englais', 'Saisonnier', 'Région actuelle uniquement'),
(42, 47, 11, '', '', '1', 1, NULL, 'Indifférent (Sur place ou autonome)', 'Darija', 'Saisonnier', 'Mobile sur tout le Maroc'),
(46, 51, 1, '', '', '1', 1, NULL, 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Région actuelle uniquement'),
(50, 55, 1, '', '', '1', 1, 'audio_profils/candidat_50.wav', 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Région actuelle uniquement'),
(51, 56, 1, '', '', '1', 1, NULL, 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Région actuelle uniquement'),
(52, 57, 5, '', '', '1', 1, NULL, 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Région actuelle uniquement'),
(53, 58, 3, '', '', '1', 1, NULL, 'Autonome (Non requis)', 'Darija', 'Saisonnier', 'Déplacements régionaux'),
(54, 59, 1, '', '', '1', 1, NULL, 'Indifférent (Sur place ou autonome)', 'Darija', 'Saisonnier', 'Mobile sur tout le Maroc'),
(55, 60, 1, '', '', '1', 1, NULL, 'Indifférent (Sur place ou autonome)', 'Darija FRANCAIS', 'Saisonnier', 'Mobile sur tout le Maroc');

-- --------------------------------------------------------

--
-- Structure de la table `utilisateur`
--

DROP TABLE IF EXISTS `utilisateur`;
CREATE TABLE `utilisateur` (
  `id_utilisateur` int(11) NOT NULL,
  `nom` varchar(50) NOT NULL,
  `prenom` varchar(50) NOT NULL,
  `cin` varchar(30) DEFAULT NULL,
  `telephone` varchar(20) NOT NULL,
  `mot_de_passe_hashe` varchar(255) NOT NULL,
  `role` varchar(30) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Déchargement des données de la table `utilisateur`
--

INSERT INTO `utilisateur` (`id_utilisateur`, `nom`, `prenom`, `cin`, `telephone`, `mot_de_passe_hashe`, `role`) VALUES
(1, 'Alami', 'Ahmed', 'AB123456', '0600000000', 'hash_test_alami', 'CANDIDAT'),
(2, 'El Amrani', 'Youssef', 'CD789012', '+212600998877', '$2a$10$ExempleDeMotDePasseHacheBcrypt...', 'RECRUTEUR'),
(5, 'Romaissa', 'Saaad', 'JC234798', '0622339988', '1234', 'CANDIDAT'),
(7, 'ZIYANI', 'SALMA', 'EU123456', '0612345678', '1234', 'CANDIDAT'),
(9, 'saaad', 'khadija', 'JC123451', '0612345676', '1234', 'CANDIDAT'),
(10, 'fatiha', 'salma', 'AA123456', '0912345678', '1234', 'CANDIDAT'),
(11, 'salma', 'khadija', 'AA123451', '0912345674', '1234', 'CANDIDAT'),
(12, 'salma', 'khadija', 'ZZ223354', '0912345611', '1234', 'CANDIDAT'),
(14, 'soussi', 'souhaila', 'VV123456', '0811223344', '1234', 'CANDIDAT'),
(16, 'salamat', 'salma', 'EU234567', '0234567890', '1234', 'CANDIDAT'),
(18, 'soad', 'aylan', 'DD123456', '0312345678', '1234', 'CANDIDAT'),
(19, 'slimani', 'aylane', 'FF123456', '0213121415', '1234', 'CANDIDAT'),
(20, 'slimanie', 'aylanee', 'DD123450', '0412876324', '1234', 'CANDIDAT'),
(21, 'Slimanie', 'salwa', 'DD132948', '0923481744', '1234', 'CANDIDAT'),
(22, 'Khadija', 'Khadija', 'EE120935', '0423895411', '1234', 'CANDIDAT'),
(23, 'semrawi', 'salima', 'JC139022', '0723456890', '1234', 'CANDIDAT'),
(25, 'jerrari', 'salma', 'BB230943', '0689643210', 'SALMA123', 'CANDIDAT'),
(26, 'remzawi', 'hmida', 'BF120976', '0655667755', 'HMIDA123', 'CANDIDAT'),
(27, 'SLIMANI', 'FATIHA', 'JJ563902', '0733227744', 'SLIMANI123', 'CANDIDAT'),
(28, 'SEMLALI', 'FADWA', 'BB234588', '0645213955', 'SEMLALI123', 'CANDIDAT'),
(29, 'SAAAD', 'MEROUNE', 'JH120943', '0533224499', 'SAAAD123', 'CANDIDAT'),
(31, 'slimani', 'sirine', 'QA123467', '0755443322', 'SIRINE123', 'CANDIDAT'),
(34, 'HILALI', 'SAMIRA', 'NB120932', '0744221097', 'SAMIRA123', 'CANDIDAT'),
(38, 'Bary', 'aya', 'JC587246', '0696955055', 'AYA123', 'CANDIDAT'),
(43, 'ziyani', 'ayoub', 'UE564236', '0799950555', 'AYOUB123', 'CANDIDAT'),
(47, 'KHADIJA', 'SEHRAWI', 'EE862453', '0597989596', 'SEHRAWI123', 'CANDIDAT'),
(51, 'souhaila', 'zer9awi', 'JJ123456', '0566443322', 'SOUHAILA123', 'CANDIDAT'),
(55, 'semlali', 'romaissa', 'JC345678', '0699556611', 'SAAAD1234', 'CANDIDAT'),
(56, 'SOAD', 'AHMAD', 'BE234567', '0744002211', 'SAAAD1234', 'CANDIDAT'),
(57, 'SALAMAT', 'SALWA', 'EM682453', '0769955055', 'SAAAD12345', 'CANDIDAT'),
(58, 'SALAWE', 'SALAMATE', 'ME682453', '0569955055', 'SAAAD12', 'CANDIDAT'),
(59, 'SLAMATE', 'SLWAE', 'PO682453', '0769995505', 'DAAAD123', 'CANDIDAT'),
(60, 'SALAMIE', 'SALMAE', 'BN682453', '0669955253', 'XAAAX123', 'CANDIDAT');

--
-- Index pour les tables déchargées
--

--
-- Index pour la table `affectation`
--
ALTER TABLE `affectation`
  ADD PRIMARY KEY (`id_affectation`),
  ADD KEY `idx_affectation_candidat_statut` (`id_candidat`,`statut`),
  ADD KEY `idx_affectation_mission` (`id_mission`);

--
-- Index pour la table `catalogue_competence`
--
ALTER TABLE `catalogue_competence`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `nom_competence` (`nom_competence`);

--
-- Index pour la table `code_otp`
--
ALTER TABLE `code_otp`
  ADD PRIMARY KEY (`id_otp`),
  ADD KEY `idx_otp_telephone_utilise_exp` (`telephone`,`est_utilise`,`date_expiration`);

--
-- Index pour la table `competence`
--
ALTER TABLE `competence`
  ADD PRIMARY KEY (`id_competence`),
  ADD KEY `id_travailleur` (`id_travailleur`),
  ADD KEY `idx_competence_nom` (`nom_competence`);

--
-- Index pour la table `demande_conge`
--
ALTER TABLE `demande_conge`
  ADD PRIMARY KEY (`id_conge`),
  ADD KEY `id_candidat` (`id_candidat`);

--
-- Index pour la table `demande_personnel`
--
ALTER TABLE `demande_personnel`
  ADD PRIMARY KEY (`id_mission`),
  ADD KEY `id_entreprise` (`id_entreprise`),
  ADD KEY `idx_mission_statut_dates` (`statut`,`date_debut`,`date_fin`),
  ADD KEY `idx_mission_lieu` (`lieu`);

--
-- Index pour la table `disponibilite`
--
ALTER TABLE `disponibilite`
  ADD PRIMARY KEY (`id_disponibilite`),
  ADD KEY `idx_disponibilite_travailleur_dates` (`id_travailleur`,`date_debut`,`date_fin`),
  ADD KEY `idx_disponibilite_statut` (`statut`);

--
-- Index pour la table `entreprise_agricole`
--
ALTER TABLE `entreprise_agricole`
  ADD PRIMARY KEY (`id_entreprise`),
  ADD KEY `idx_entreprise_statut` (`statut`),
  ADD KEY `idx_entreprise_region` (`region`);

--
-- Index pour la table `notification`
--
ALTER TABLE `notification`
  ADD PRIMARY KEY (`id_notification`),
  ADD KEY `id_mission` (`id_mission`),
  ADD KEY `idx_notification_candidat_statut` (`id_candidat`,`statut_envoi`),
  ADD KEY `idx_notification_date_envoi` (`date_envoi`);

--
-- Index pour la table `region`
--
ALTER TABLE `region`
  ADD PRIMARY KEY (`id_region`),
  ADD UNIQUE KEY `nom_region` (`nom_region`);

--
-- Index pour la table `travailleur`
--
ALTER TABLE `travailleur`
  ADD PRIMARY KEY (`id_candidat`),
  ADD KEY `id_utilisateur` (`id_utilisateur`),
  ADD KEY `idx_travailleur_region_dispo` (`id_region`,`disponibilite`),
  ADD KEY `idx_travailleur_disponibilite` (`disponibilite`);

--
-- Index pour la table `utilisateur`
--
ALTER TABLE `utilisateur`
  ADD PRIMARY KEY (`id_utilisateur`),
  ADD UNIQUE KEY `telephone` (`telephone`),
  ADD UNIQUE KEY `cin` (`cin`),
  ADD KEY `idx_utilisateur_role` (`role`);

--
-- AUTO_INCREMENT pour les tables déchargées
--

--
-- AUTO_INCREMENT pour la table `affectation`
--
ALTER TABLE `affectation`
  MODIFY `id_affectation` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=226;

--
-- AUTO_INCREMENT pour la table `catalogue_competence`
--
ALTER TABLE `catalogue_competence`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=74;

--
-- AUTO_INCREMENT pour la table `code_otp`
--
ALTER TABLE `code_otp`
  MODIFY `id_otp` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=25;

--
-- AUTO_INCREMENT pour la table `competence`
--
ALTER TABLE `competence`
  MODIFY `id_competence` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=158;

--
-- AUTO_INCREMENT pour la table `demande_conge`
--
ALTER TABLE `demande_conge`
  MODIFY `id_conge` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=20;

--
-- AUTO_INCREMENT pour la table `demande_personnel`
--
ALTER TABLE `demande_personnel`
  MODIFY `id_mission` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=33;

--
-- AUTO_INCREMENT pour la table `disponibilite`
--
ALTER TABLE `disponibilite`
  MODIFY `id_disponibilite` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=21;

--
-- AUTO_INCREMENT pour la table `entreprise_agricole`
--
ALTER TABLE `entreprise_agricole`
  MODIFY `id_entreprise` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT pour la table `notification`
--
ALTER TABLE `notification`
  MODIFY `id_notification` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=139;

--
-- AUTO_INCREMENT pour la table `region`
--
ALTER TABLE `region`
  MODIFY `id_region` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=16;

--
-- AUTO_INCREMENT pour la table `travailleur`
--
ALTER TABLE `travailleur`
  MODIFY `id_candidat` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=56;

--
-- AUTO_INCREMENT pour la table `utilisateur`
--
ALTER TABLE `utilisateur`
  MODIFY `id_utilisateur` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=61;

--
-- Contraintes pour les tables déchargées
--

--
-- Contraintes pour la table `affectation`
--
ALTER TABLE `affectation`
  ADD CONSTRAINT `affectation_ibfk_1` FOREIGN KEY (`id_candidat`) REFERENCES `travailleur` (`id_candidat`) ON DELETE CASCADE,
  ADD CONSTRAINT `affectation_ibfk_2` FOREIGN KEY (`id_mission`) REFERENCES `demande_personnel` (`id_mission`) ON DELETE CASCADE;

--
-- Contraintes pour la table `competence`
--
ALTER TABLE `competence`
  ADD CONSTRAINT `competence_ibfk_1` FOREIGN KEY (`id_travailleur`) REFERENCES `travailleur` (`id_candidat`) ON DELETE CASCADE;

--
-- Contraintes pour la table `demande_conge`
--
ALTER TABLE `demande_conge`
  ADD CONSTRAINT `demande_conge_ibfk_1` FOREIGN KEY (`id_candidat`) REFERENCES `travailleur` (`id_candidat`) ON DELETE CASCADE;

--
-- Contraintes pour la table `demande_personnel`
--
ALTER TABLE `demande_personnel`
  ADD CONSTRAINT `demande_personnel_ibfk_1` FOREIGN KEY (`id_entreprise`) REFERENCES `entreprise_agricole` (`id_entreprise`) ON DELETE CASCADE;

--
-- Contraintes pour la table `disponibilite`
--
ALTER TABLE `disponibilite`
  ADD CONSTRAINT `disponibilite_ibfk_1` FOREIGN KEY (`id_travailleur`) REFERENCES `travailleur` (`id_candidat`) ON DELETE CASCADE;

--
-- Contraintes pour la table `notification`
--
ALTER TABLE `notification`
  ADD CONSTRAINT `notification_ibfk_1` FOREIGN KEY (`id_candidat`) REFERENCES `travailleur` (`id_candidat`) ON DELETE CASCADE,
  ADD CONSTRAINT `notification_ibfk_2` FOREIGN KEY (`id_mission`) REFERENCES `demande_personnel` (`id_mission`) ON DELETE SET NULL;

--
-- Contraintes pour la table `travailleur`
--
ALTER TABLE `travailleur`
  ADD CONSTRAINT `travailleur_ibfk_1` FOREIGN KEY (`id_utilisateur`) REFERENCES `utilisateur` (`id_utilisateur`) ON DELETE CASCADE,
  ADD CONSTRAINT `travailleur_ibfk_2` FOREIGN KEY (`id_region`) REFERENCES `region` (`id_region`) ON DELETE SET NULL;
COMMIT;

