package com.ommp.statistika.config;

import com.ommp.statistika.entity.CodeNSH;
import com.ommp.statistika.entity.Port;
import com.ommp.statistika.entity.Role;
import com.ommp.statistika.entity.TypeMarchandise;
import com.ommp.statistika.entity.Utilisateur;
import com.ommp.statistika.repository.CodeNshRepository;
import com.ommp.statistika.repository.PortRepository;
import com.ommp.statistika.repository.TypeMarchandiseRepository;
import com.ommp.statistika.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
public class DataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    public CommandLineRunner initData(UtilisateurRepository utilisateurRepository,
                                      PortRepository portRepository,
                                      TypeMarchandiseRepository typeMarchandiseRepository,
                                      CodeNshRepository codeNshRepository,
                                      PasswordEncoder passwordEncoder,
                                      @Value("${INITIAL_USERS_PASSWORD:}") String initialUsersPassword) {
        return args -> {
            logger.info("Starting DataInitializer");
            // Seed reference data for types_marchandise (only if empty)
            if (typeMarchandiseRepository.count() == 0) {
                List<TypeMarchandise> typesMarchandise = List.of(
                    // Hydrocarbons
                    TypeMarchandise.builder().code("HYD").libelle("Hydrocarbures").build(),
                    TypeMarchandise.builder().code("CARB").libelle("Carburants").build(),
                    TypeMarchandise.builder().code("PETROL").libelle("Pétrole brut").build(),
                    TypeMarchandise.builder().code("FUEL").libelle("Fuel").build(),
                    TypeMarchandise.builder().code("GAZ").libelle("Gaz").build(),
                    TypeMarchandise.builder().code("OIL").libelle("Huiles").build(),
                    TypeMarchandise.builder().code("ESSENCE").libelle("Essence").build(),
                    TypeMarchandise.builder().code("DIESEL").libelle("Diesel").build(),
                    TypeMarchandise.builder().code("KEROSENE").libelle("Kérosène").build(),
                    TypeMarchandise.builder().code("MAZOUT").libelle("Mazout").build(),
                    TypeMarchandise.builder().code("GPL").libelle("GPL").build(),
                    // Containers
                    TypeMarchandise.builder().code("CN").libelle("Conteneurs").build(),
                    TypeMarchandise.builder().code("CNT").libelle("Conteneurs").build(),
                    TypeMarchandise.builder().code("CONT").libelle("Conteneurs").build(),
                    TypeMarchandise.builder().code("CONTAINER").libelle("Conteneurs").build(),
                    TypeMarchandise.builder().code("ISO").libelle("Conteneurs ISO").build(),
                    // Rolling units
                    TypeMarchandise.builder().code("TR").libelle("Camions").build(),
                    TypeMarchandise.builder().code("TRL").libelle("Remorques").build(),
                    TypeMarchandise.builder().code("CAMION").libelle("Camions").build(),
                    TypeMarchandise.builder().code("REMORQUE").libelle("Remorques").build(),
                    TypeMarchandise.builder().code("TRUCK").libelle("Camions").build(),
                    TypeMarchandise.builder().code("TRAILER").libelle("Remorques").build(),
                    TypeMarchandise.builder().code("VEHICULE").libelle("Véhicules").build(),
                    TypeMarchandise.builder().code("ROLLING").libelle("Unités roulantes").build(),
                    TypeMarchandise.builder().code("UR").libelle("Unités roulantes").build(),
                    TypeMarchandise.builder().code("UNIT_ROULANTE").libelle("Unités roulantes").build(),
                    // General
                    TypeMarchandise.builder().code("VRAC").libelle("Vrac").build(),
                    TypeMarchandise.builder().code("GENERAL").libelle("Marchandises générales").build()
                );
                typeMarchandiseRepository.saveAll(typesMarchandise);
                logger.info("Seeded {} TypeMarchandise entries", typesMarchandise.size());
            }

            // Seed reference data for codes_nsh (Tunisian Harmonized System - sample codes)
            if (codeNshRepository.count() == 0) {
                List<CodeNSH> codesNsh = List.of(
                    CodeNSH.builder().code("01").libelle("Animaux vivants").codeFamille("01").build(),
                    CodeNSH.builder().code("02").libelle("Viande et abats comestibles").codeFamille("02").build(),
                    CodeNSH.builder().code("04").libelle("Lait et produits laitiers").codeFamille("04").build(),
                    CodeNSH.builder().code("07").libelle("Légumes, plantes, racines").codeFamille("07").build(),
                    CodeNSH.builder().code("08").libelle("Fruits comestibles").codeFamille("08").build(),
                    CodeNSH.builder().code("09").libelle("Café, thé, épices").codeFamille("09").build(),
                    CodeNSH.builder().code("10").libelle("Céréales").codeFamille("10").build(),
                    CodeNSH.builder().code("15").libelle("Graisses et huiles").codeFamille("15").build(),
                    CodeNSH.builder().code("27").libelle("Combustibles minéraux").codeFamille("27").build(),
                    CodeNSH.builder().code("2701").libelle("Huiles minérales").codeFamille("27").build(),
                    CodeNSH.builder().code("28").libelle("Produits chimiques inorganiques").codeFamille("28").build(),
                    CodeNSH.builder().code("29").libelle("Produits chimiques organiques").codeFamille("29").build(),
                    CodeNSH.builder().code("30").libelle("Produits pharmaceutiques").codeFamille("30").build(),
                    CodeNSH.builder().code("39").libelle("Matières plastiques").codeFamille("39").build(),
                    CodeNSH.builder().code("40").libelle("Caoutchouc").codeFamille("40").build(),
                    CodeNSH.builder().code("44").libelle("Bois et charbon de bois").codeFamille("44").build(),
                    CodeNSH.builder().code("47").libelle("Pâtes de bois").codeFamille("47").build(),
                    CodeNSH.builder().code("48").libelle("Papier et carton").codeFamille("48").build(),
                    CodeNSH.builder().code("52").libelle("Coton").codeFamille("52").build(),
                    CodeNSH.builder().code("54").libelle("Filaments synthétiques").codeFamille("54").build(),
                    CodeNSH.builder().code("55").libelle("Fibres synthétiques").codeFamille("55").build(),
                    CodeNSH.builder().code("56").libelle("Ouate et feutres").codeFamille("56").build(),
                    CodeNSH.builder().code("57").libelle("Tapis et textiles").codeFamille("57").build(),
                    CodeNSH.builder().code("61").libelle("Vêtements tricotés").codeFamille("61").build(),
                    CodeNSH.builder().code("62").libelle("Vêtements non tricotés").codeFamille("62").build(),
                    CodeNSH.builder().code("63").libelle("Autres textiles").codeFamille("63").build(),
                    CodeNSH.builder().code("64").libelle("Chaussures").codeFamille("64").build(),
                    CodeNSH.builder().code("70").libelle("Verre et ouvrages").codeFamille("70").build(),
                    CodeNSH.builder().code("71").libelle("Perles et pierres précieuses").codeFamille("71").build(),
                    CodeNSH.builder().code("72").libelle("Fonte et acier").codeFamille("72").build(),
                    CodeNSH.builder().code("73").libelle("Ouvrages en fer").codeFamille("73").build(),
                    CodeNSH.builder().code("74").libelle("Cuivre et ouvrages").codeFamille("74").build(),
                    CodeNSH.builder().code("76").libelle("Aluminium et ouvrages").codeFamille("76").build(),
                    CodeNSH.builder().code("84").libelle("Réacteurs nucléaires").codeFamille("84").build(),
                    CodeNSH.builder().code("85").libelle("Machines électriques").codeFamille("85").build(),
                    CodeNSH.builder().code("86").libelle("Véhicules ferroviaires").codeFamille("86").build(),
                    CodeNSH.builder().code("87").libelle("Véhicules automobiles").codeFamille("87").build(),
                    CodeNSH.builder().code("88").libelle("Aéronefs").codeFamille("88").build(),
                    CodeNSH.builder().code("89").libelle("Navires et bateaux").codeFamille("89").build(),
                    CodeNSH.builder().code("90").libelle("Instruments d'optique").codeFamille("90").build(),
                    CodeNSH.builder().code("94").libelle("Meubles").codeFamille("94").build(),
                    CodeNSH.builder().code("95").libelle("Jouets et jeux").codeFamille("95").build()
                );
                codeNshRepository.saveAll(codesNsh);
                logger.info("Seeded {} CodeNSH entries", codesNsh.size());
            }
            if (portRepository.count() == 0) {
                List<Port> ports = List.of(
                    Port.builder().codePort("LG").nomPort("La Goulette").locode("TNLGN").build(),
                    Port.builder().codePort("BZ").nomPort("Bizerte").locode("TNBIZ").build(),
                    Port.builder().codePort("SS").nomPort("Sousse").locode("TNSUS").build(),
                    Port.builder().codePort("SF").nomPort("Sfax").locode("TNSFA").build(),
                    Port.builder().codePort("GB").nomPort("Gabès").locode("TNGAE").build(),
                    Port.builder().codePort("RD").nomPort("Radès").locode("TNRDS").build(),
                    Port.builder().codePort("ZZ").nomPort("Zarzis").locode("TNZAR").build()
                );
                portRepository.saveAll(ports);
                logger.info("Seeded {} Port entries", ports.size());
            } else {
                // Update existing ports with LOCODE if missing
                List<Port> allPorts = portRepository.findAll();
                for (Port port : allPorts) {
                    if (port.getLocode() == null || port.getLocode().isBlank()) {
                        switch (port.getCodePort()) {
                            case "LG": port.setLocode("TNLGN"); break;
                            case "BZ": port.setLocode("TNBIZ"); break;
                            case "SS": port.setLocode("TNSUS"); break;
                            case "SF": port.setLocode("TNSFA"); break;
                            case "GB": port.setLocode("TNGAE"); break;
                            case "RD": port.setLocode("TNRDS"); break;
                            case "ZZ": port.setLocode("TNZAR"); break;
                        }
                        portRepository.save(port);
                    }
                }
            }

            Port portGoulette = portRepository.findByCodePort("LG").orElse(null);
            Port portBizerte = portRepository.findByCodePort("BZ").orElse(null);
            Port portSousse = portRepository.findByCodePort("SS").orElse(null);
            Port portSfax = portRepository.findByCodePort("SF").orElse(null);
            Port portGabes = portRepository.findByCodePort("GB").orElse(null);
            Port portRades = portRepository.findByCodePort("RD").orElse(null);
            Port portZarzis = portRepository.findByCodePort("ZZ").orElse(null);

            if (utilisateurRepository.count() == 0) {
                if (initialUsersPassword.isBlank()) {
                    logger.warn("No initial users created. Set INITIAL_USERS_PASSWORD to seed local demo accounts.");
                } else {
                    List<Utilisateur> comptes = List.of(
                    Utilisateur.builder()
                        .nom("Admin")
                        .prenom("OMMP")
                        .email("admin@example.invalid")
                        .motDePasse(passwordEncoder.encode(initialUsersPassword))
                        .role(Role.ADMIN_DED)
                        .actif(true)
                        .derniereConnexion(LocalDateTime.now())
                        .port(null)
                        .build(),
                    Utilisateur.builder()
                        .nom("Agent")
                        .prenom("La Goulette")
                        .email("goulette@example.invalid")
                        .motDePasse(passwordEncoder.encode(initialUsersPassword))
                        .role(Role.AGENT_PORT)
                        .actif(true)
                        .derniereConnexion(LocalDateTime.now())
                        .port(portGoulette)
                        .build(),
                    Utilisateur.builder()
                        .nom("Agent")
                        .prenom("Rades")
                        .email("rades@example.invalid")
                        .motDePasse(passwordEncoder.encode(initialUsersPassword))
                        .role(Role.AGENT_PORT)
                        .actif(true)
                        .derniereConnexion(LocalDateTime.now())
                        .port(portRades)
                        .build(),
                    Utilisateur.builder()
                        .nom("Agent")
                        .prenom("Bizerte")
                        .email("bizerte@example.invalid")
                        .motDePasse(passwordEncoder.encode(initialUsersPassword))
                        .role(Role.AGENT_PORT)
                        .actif(true)
                        .derniereConnexion(LocalDateTime.now())
                        .port(portBizerte)
                        .build(),
                    Utilisateur.builder()
                        .nom("Agent")
                        .prenom("Sousse")
                        .email("sousse@example.invalid")
                        .motDePasse(passwordEncoder.encode(initialUsersPassword))
                        .role(Role.AGENT_PORT)
                        .actif(true)
                        .derniereConnexion(LocalDateTime.now())
                        .port(portSousse)
                        .build(),
                    Utilisateur.builder()
                        .nom("Agent")
                        .prenom("Sfax")
                        .email("sfax@example.invalid")
                        .motDePasse(passwordEncoder.encode(initialUsersPassword))
                        .role(Role.AGENT_PORT)
                        .actif(true)
                        .derniereConnexion(LocalDateTime.now())
                        .port(portSfax)
                        .build(),
                    Utilisateur.builder()
                        .nom("Agent")
                        .prenom("Gabès")
                        .email("gabes@example.invalid")
                        .motDePasse(passwordEncoder.encode(initialUsersPassword))
                        .role(Role.AGENT_PORT)
                        .actif(true)
                        .derniereConnexion(LocalDateTime.now())
                        .port(portGabes)
                        .build(),
                    Utilisateur.builder()
                        .nom("Agent")
                        .prenom("Zarzis")
                        .email("zarzis@example.invalid")
                        .motDePasse(passwordEncoder.encode(initialUsersPassword))
                        .role(Role.AGENT_PORT)
                        .actif(true)
                        .derniereConnexion(LocalDateTime.now())
                        .port(portZarzis)
                        .build()
                    );
                    utilisateurRepository.saveAll(comptes);
                    logger.info("Seeded {} Utilisateur entries", comptes.size());
                }
            }
            logger.info("DataInitializer completed");
        };
    }
}
