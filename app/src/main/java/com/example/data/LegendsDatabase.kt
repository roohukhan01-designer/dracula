package com.example.data

import com.example.data.model.FootballPlayer
import com.example.data.model.Formation
import com.example.data.model.Position
import com.example.data.model.PreferredFoot as Foot
import com.example.data.model.Squad
import kotlin.random.Random

/**
 * Curated database of real football legends and modern icons with authentic jersey numbers,
 * nationalities, birth years, playstyles, and balanced match-engine stats.
 */
object LegendsDatabase {

    val allPlayers: List<FootballPlayer> = listOf(
        // ==================== FORWARDS (FW) ====================
        FootballPlayer("pele", "Pelé", "Edson Arantes do Nascimento", 10, 98, Position.FW, "Brazil", "BRA", "🇧🇷", 1940, 95, 97, 93, 97, 56, 84, Foot.BOTH, "The King", "Classic"),
        FootballPlayer("messi", "Messi", "Lionel Andrés Messi", 10, 98, Position.FW, "Argentina", "ARG", "🇦🇷", 1987, 92, 96, 97, 99, 38, 72, Foot.LEFT, "Magic Dribbler", "Modern"),
        FootballPlayer("r9", "Ronaldo Nazário", "Ronaldo Luís Nazário de Lima", 9, 96, Position.FW, "Brazil", "BRA", "🇧🇷", 1976, 97, 96, 83, 96, 44, 86, Foot.RIGHT, "El Fenómeno", "Golden"),
        FootballPlayer("cr7", "Cristiano Ronaldo", "Cristiano Ronaldo dos Santos Aveiro", 7, 95, Position.FW, "Portugal", "POR", "🇵🇹", 1985, 93, 97, 84, 91, 35, 90, Foot.RIGHT, "Aerial Cannon", "Modern"),
        FootballPlayer("mbappe", "Mbappé", "Kylian Mbappé Lottin", 9, 94, Position.FW, "France", "FRA", "🇫🇷", 1998, 99, 92, 83, 93, 37, 82, Foot.RIGHT, "Jet Acceleration", "Modern"),
        FootballPlayer("distefano", "Di Stéfano", "Alfredo Di Stéfano", 9, 94, Position.FW, "Spain", "ESP", "🇪🇸", 1926, 90, 94, 91, 92, 68, 86, Foot.BOTH, "Total Forward", "Classic"),
        FootballPlayer("puskas", "Puskás", "Ferenc Puskás", 10, 94, Position.FW, "Hungary", "HUN", "🇭🇺", 1927, 87, 98, 89, 92, 42, 79, Foot.LEFT, "Galloping Major", "Classic"),
        FootballPlayer("eusebio", "Eusébio", "Eusébio da Silva Ferreira", 13, 93, Position.FW, "Portugal", "POR", "🇵🇹", 1942, 95, 94, 84, 92, 46, 84, Foot.RIGHT, "Black Panther", "Classic"),
        FootballPlayer("henry", "Henry", "Thierry Daniel Henry", 14, 93, Position.FW, "France", "FRA", "🇫🇷", 1977, 96, 92, 85, 92, 45, 81, Foot.RIGHT, "Finesse King", "Golden"),
        FootballPlayer("vanbasten", "Van Basten", "Marco van Basten", 9, 93, Position.FW, "Netherlands", "NED", "🇳🇱", 1964, 88, 95, 84, 89, 44, 85, Foot.RIGHT, "Volley Master", "Golden"),
        FootballPlayer("haaland", "Haaland", "Erling Braut Haaland", 9, 92, Position.FW, "Norway", "NOR", "🇳🇴", 2000, 93, 95, 72, 82, 45, 94, Foot.LEFT, "Goal Machine", "Modern"),
        FootballPlayer("vinicius", "Vinícius Jr", "Vinícius José Paixão", 7, 92, Position.FW, "Brazil", "BRA", "🇧🇷", 2000, 97, 87, 83, 94, 34, 74, Foot.RIGHT, "Touchline Wizard", "Modern"),
        FootballPlayer("romario", "Romário", "Romário de Souza Faria", 11, 92, Position.FW, "Brazil", "BRA", "🇧🇷", 1966, 91, 94, 79, 92, 36, 72, Foot.RIGHT, "Box Poacher", "Golden"),
        FootballPlayer("muller", "Gerd Müller", "Gerhard Müller", 13, 93, Position.FW, "Germany", "GER", "🇩🇪", 1945, 83, 96, 77, 84, 48, 86, Foot.RIGHT, "Der Bomber", "Classic"),
        FootballPlayer("best", "George Best", "George Best", 7, 92, Position.FW, "N. Ireland", "NIR", "🇬🇧", 1946, 93, 89, 86, 96, 48, 72, Foot.BOTH, "Fifth Beatle", "Classic"),
        FootballPlayer("garrincha", "Garrincha", "Manoel Francisco dos Santos", 7, 93, Position.FW, "Brazil", "BRA", "🇧🇷", 1933, 94, 85, 88, 97, 42, 74, Foot.RIGHT, "Joy of People", "Classic"),
        FootballPlayer("neymar", "Neymar Jr", "Neymar da Silva Santos Jr", 10, 91, Position.FW, "Brazil", "BRA", "🇧🇷", 1992, 91, 87, 88, 95, 36, 68, Foot.RIGHT, "Flair Genius", "Modern"),
        FootballPlayer("suarez", "Suárez", "Luis Alberto Suárez", 9, 91, Position.FW, "Uruguay", "URU", "🇺🇾", 1987, 86, 93, 84, 88, 52, 87, Foot.RIGHT, "Relentless 9", "Modern"),
        FootballPlayer("lewandowski", "Lewandowski", "Robert Lewandowski", 9, 91, Position.FW, "Poland", "POL", "🇵🇱", 1988, 82, 94, 81, 86, 44, 88, Foot.RIGHT, "Clinical Striker", "Modern"),
        FootballPlayer("benzema", "Benzema", "Karim Mostafa Benzema", 9, 91, Position.FW, "France", "FRA", "🇫🇷", 1987, 83, 91, 86, 89, 42, 82, Foot.RIGHT, "Link-up 9", "Modern"),
        FootballPlayer("salah", "Salah", "Mohamed Salah Hamed", 11, 91, Position.FW, "Egypt", "EGY", "🇪🇬", 1992, 93, 90, 84, 91, 45, 76, Foot.LEFT, "Cut-inside Ace", "Modern"),
        FootballPlayer("rooney", "Rooney", "Wayne Mark Rooney", 10, 90, Position.FW, "England", "ENG", "🏴󠁧󠁢󠁥󠁮󠁧󠁿", 1985, 87, 91, 85, 87, 57, 90, Foot.RIGHT, "Powerhouse 10", "Golden"),
        FootballPlayer("drogba", "Drogba", "Didier Yves Drogba", 11, 90, Position.FW, "Ivory Coast", "CIV", "🇨🇮", 1978, 86, 91, 76, 83, 49, 95, Foot.RIGHT, "Big Game King", "Golden"),
        FootballPlayer("etoo", "Eto'o", "Samuel Eto'o Fils", 9, 90, Position.FW, "Cameroon", "CMR", "CM", 1981, 94, 91, 78, 89, 44, 81, Foot.RIGHT, "Lethal Pace", "Golden"),
        FootballPlayer("shevchenko", "Shevchenko", "Andriy Shevchenko", 7, 90, Position.FW, "Ukraine", "UKR", "🇺🇦", 1976, 91, 92, 80, 88, 45, 82, Foot.RIGHT, "Tsar of Milan", "Golden"),
        FootballPlayer("ibrahimovic", "Ibrahimović", "Zlatan Ibrahimović", 11, 90, Position.FW, "Sweden", "SWE", "🇸🇪", 1981, 80, 93, 82, 87, 42, 93, Foot.RIGHT, "Acrobat 9", "Modern"),
        FootballPlayer("bergkamp", "Bergkamp", "Dennis Bergkamp", 10, 90, Position.FW, "Netherlands", "NED", "🇳🇱", 1969, 82, 89, 91, 92, 42, 76, Foot.RIGHT, "Iceman Touch", "Golden"),
        FootballPlayer("stoichkov", "Stoichkov", "Hristo Stoichkov", 8, 90, Position.FW, "Bulgaria", "BUL", "🇧🇬", 1966, 91, 91, 86, 89, 48, 84, Foot.LEFT, "Fierce Cannon", "Golden"),
        FootballPlayer("yamal", "Yamal", "Lamine Yamal Nasraoui", 19, 89, Position.FW, "Spain", "ESP", "🇪🇸", 2007, 91, 82, 86, 93, 35, 66, Foot.LEFT, "Wunderkind", "Modern"),
        FootballPlayer("kane", "Harry Kane", "Harry Edward Kane", 9, 90, Position.FW, "England", "ENG", "🏴󠁧󠁢󠁥󠁮󠁧󠁿", 1993, 76, 94, 87, 83, 49, 86, Foot.RIGHT, "Playmaker 9", "Modern"),
        FootballPlayer("batistuta", "Batistuta", "Gabriel Omar Batistuta", 9, 90, Position.FW, "Argentina", "ARG", "🇦🇷", 1969, 85, 95, 76, 82, 44, 90, Foot.RIGHT, "Batigol", "Golden"),
        FootballPlayer("raum", "Raúl", "Raúl González Blanco", 7, 89, Position.FW, "Spain", "ESP", "🇪🇸", 1977, 85, 90, 83, 88, 48, 76, Foot.LEFT, "Madrid Prince", "Golden"),
        FootballPlayer("figo", "Luís Figo", "Luís Filipe Madeira Caeiro Figo", 7, 90, Position.FW, "Portugal", "POR", "🇵🇹", 1972, 87, 86, 90, 91, 47, 79, Foot.RIGHT, "Master Crosser", "Golden"),
        FootballPlayer("delpiero", "Del Piero", "Alessandro Del Piero", 10, 90, Position.FW, "Italy", "ITA", "🇮🇹", 1974, 84, 91, 88, 91, 42, 72, Foot.RIGHT, "Pinturicchio", "Golden"),
        FootballPlayer("saka", "Saka", "Bukayo Ayoyinka Saka", 7, 88, Position.FW, "England", "ENG", "🏴󠁧󠁢󠁥󠁮󠁧󠁿", 2001, 89, 84, 84, 89, 60, 74, Foot.LEFT, "Starboy", "Modern"),
        FootballPlayer("son", "Son", "Son Heung-min", 7, 88, Position.FW, "South Korea", "KOR", "🇰🇷", 1992, 91, 89, 82, 87, 45, 75, Foot.BOTH, "Two-Foot Sniper", "Modern"),
        FootballPlayer("villa", "David Villa", "David Villa Sánchez", 7, 89, Position.FW, "Spain", "ESP", "🇪🇸", 1981, 88, 91, 82, 88, 44, 74, Foot.BOTH, "El Guaje", "Golden"),
        FootballPlayer("torres", "Torres", "Fernando Torres", 9, 88, Position.FW, "Spain", "ESP", "🇪🇸", 1984, 93, 89, 77, 86, 40, 81, Foot.RIGHT, "El Niño", "Golden"),
        FootballPlayer("cantona", "Cantona", "Éric Cantona", 7, 89, Position.FW, "France", "FRA", "🇫🇷", 1966, 80, 90, 86, 88, 52, 91, Foot.RIGHT, "King Eric", "Golden"),
        FootballPlayer("bale", "Bale", "Gareth Frank Bale", 11, 89, Position.FW, "Wales", "WAL", "🏴󠁧󠁢󠁷󠁬󠁳󠁿", 1989, 95, 89, 83, 86, 58, 84, Foot.LEFT, "Welsh Express", "Modern"),

        // ==================== MIDFIELDERS (MF) ====================
        FootballPlayer("maradona", "Maradona", "Diego Armando Maradona", 10, 97, Position.MF, "Argentina", "ARG", "🇦🇷", 1960, 92, 93, 94, 98, 42, 78, Foot.LEFT, "Hand of God", "Classic"),
        FootballPlayer("cruyff", "Cruyff", "Hendrik Johannes Cruijff", 14, 96, Position.MF, "Netherlands", "NED", "🇳🇱", 1947, 92, 91, 93, 96, 48, 76, Foot.BOTH, "Total Football", "Classic"),
        FootballPlayer("zidane", "Zidane", "Zinedine Yazid Zidane", 5, 95, Position.MF, "France", "FRA", "🇫🇷", 1972, 85, 89, 95, 96, 70, 86, Foot.BOTH, "Roulette Maestro", "Golden"),
        FootballPlayer("ronaldinho", "Ronaldinho", "Ronaldo de Assis Moreira", 10, 94, Position.MF, "Brazil", "BRA", "🇧🇷", 1980, 92, 89, 92, 97, 38, 79, Foot.RIGHT, "Joga Bonito", "Golden"),
        FootballPlayer("platini", "Platini", "Michel François Platini", 10, 94, Position.MF, "France", "FRA", "🇫🇷", 1955, 84, 92, 94, 92, 54, 77, Foot.RIGHT, "Le Roi", "Classic"),
        FootballPlayer("zico", "Zico", "Arthur Antunes Coimbra", 10, 93, Position.MF, "Brazil", "BRA", "🇧🇷", 1953, 87, 92, 93, 94, 48, 74, Foot.RIGHT, "White Pelé", "Classic"),
        FootballPlayer("xavi", "Xavi", "Xavier Hernández Creus", 6, 93, Position.MF, "Spain", "ESP", "🇪🇸", 1980, 78, 78, 97, 92, 72, 68, Foot.RIGHT, "Tiki-Taka Brain", "Golden"),
        FootballPlayer("iniesta", "Iniesta", "Andrés Iniesta Luján", 8, 93, Position.MF, "Spain", "ESP", "🇪🇸", 1984, 83, 82, 95, 96, 65, 68, Foot.RIGHT, "El Ilusionista", "Golden"),
        FootballPlayer("matthaus", "Matthäus", "Lothar Herbert Matthäus", 10, 93, Position.MF, "Germany", "GER", "🇩🇪", 1961, 88, 89, 90, 85, 89, 89, Foot.RIGHT, "Box-to-Box King", "Golden"),
        FootballPlayer("modric", "Modrić", "Luka Modrić", 10, 92, Position.MF, "Croatia", "CRO", "🇭🇷", 1985, 80, 80, 95, 93, 74, 72, Foot.RIGHT, "Trivela Engine", "Modern"),
        FootballPlayer("kdb", "De Bruyne", "Kevin De Bruyne", 17, 92, Position.MF, "Belgium", "BEL", "🇧🇪", 1991, 80, 88, 96, 88, 66, 79, Foot.RIGHT, "Assist Architect", "Modern"),
        FootballPlayer("gullit", "Gullit", "Ruud Gullit", 10, 92, Position.MF, "Netherlands", "NED", "🇳🇱", 1962, 89, 88, 89, 89, 81, 91, Foot.RIGHT, "Complete Icon", "Golden"),
        FootballPlayer("pirlo", "Pirlo", "Andrea Pirlo", 21, 91, Position.MF, "Italy", "ITA", "🇮🇹", 1979, 72, 83, 96, 89, 68, 69, Foot.RIGHT, "The Architect", "Golden"),
        FootballPlayer("kaka", "Kaká", "Ricardo Izecson dos Santos", 22, 91, Position.MF, "Brazil", "BRA", "🇧🇷", 1982, 92, 88, 89, 92, 46, 76, Foot.RIGHT, "Gliding Stride", "Golden"),
        FootballPlayer("baggio", "Baggio", "Roberto Baggio", 10, 92, Position.MF, "Italy", "ITA", "🇮🇹", 1967, 86, 89, 90, 95, 42, 68, Foot.RIGHT, "Divine Ponytail", "Golden"),
        FootballPlayer("rodri", "Rodri", "Rodrigo Hernández Cascante", 16, 91, Position.MF, "Spain", "ESP", "🇪🇸", 1996, 72, 80, 91, 84, 88, 89, Foot.RIGHT, "Metronome", "Modern"),
        FootballPlayer("bellingham", "Bellingham", "Jude Victor Bellingham", 5, 91, Position.MF, "England", "ENG", "🏴󠁧󠁢󠁥󠁮󠁧󠁿", 2003, 86, 87, 86, 89, 79, 88, Foot.RIGHT, "Hey Jude", "Modern"),
        FootballPlayer("kroos", "Kroos", "Toni Kroos", 8, 90, Position.MF, "Germany", "GER", "🇩🇪", 1990, 68, 84, 96, 85, 74, 72, Foot.RIGHT, "Sniper Pass", "Modern"),
        FootballPlayer("vieira", "Vieira", "Patrick Vieira", 4, 90, Position.MF, "France", "FRA", "🇫🇷", 1976, 83, 80, 84, 83, 90, 93, Foot.RIGHT, "Invincible Wall", "Golden"),
        FootballPlayer("rijkaard", "Rijkaard", "Franklin Edmundo Rijkaard", 8, 90, Position.MF, "Netherlands", "NED", "🇳🇱", 1962, 80, 81, 87, 83, 91, 90, Foot.RIGHT, "Anchor Icon", "Golden"),
        FootballPlayer("gerrard", "Gerrard", "Steven George Gerrard", 8, 90, Position.MF, "England", "ENG", "🏴󠁧󠁢󠁥󠁮󠁧󠁿", 1980, 83, 89, 90, 83, 80, 87, Foot.RIGHT, "Captain Fantastic", "Golden"),
        FootballPlayer("lampard", "Lampard", "Frank James Lampard", 8, 89, Position.MF, "England", "ENG", "🏴󠁧󠁢󠁥󠁮󠁧󠁿", 1978, 77, 91, 88, 82, 71, 82, Foot.RIGHT, "Late Runner", "Golden"),
        FootballPlayer("scholes", "Scholes", "Paul Scholes", 18, 89, Position.MF, "England", "ENG", "🏴󠁧󠁢󠁥󠁮󠁧󠁿", 1974, 75, 89, 94, 84, 73, 75, Foot.RIGHT, "Ping Master", "Golden"),
        FootballPlayer("busquets", "Busquets", "Sergio Busquets Burgos", 5, 89, Position.MF, "Spain", "ESP", "🇪🇸", 1988, 66, 65, 92, 84, 88, 82, Foot.RIGHT, "Press Resistant", "Modern"),
        FootballPlayer("kante", "Kanté", "N'Golo Kanté", 7, 89, Position.MF, "France", "FRA", "🇫🇷", 1991, 86, 69, 82, 83, 92, 88, Foot.RIGHT, "Endless Lungs", "Modern"),
        FootballPlayer("seedorf", "Seedorf", "Clarence Clyde Seedorf", 10, 89, Position.MF, "Netherlands", "NED", "🇳🇱", 1976, 82, 87, 88, 88, 76, 89, Foot.RIGHT, "Four-Time Champ", "Golden"),
        FootballPlayer("makelele", "Makélélé", "Claude Makélélé", 4, 88, Position.MF, "France", "FRA", "🇫🇷", 1973, 80, 62, 81, 79, 92, 86, Foot.RIGHT, "The Role", "Golden"),
        FootballPlayer("pedri", "Pedri", "Pedro González López", 8, 88, Position.MF, "Spain", "ESP", "🇪🇸", 2002, 81, 74, 90, 91, 70, 70, Foot.RIGHT, "Silk Touch", "Modern"),
        FootballPlayer("valverde", "Valverde", "Federico Santiago Valverde", 8, 89, Position.MF, "Uruguay", "URU", "🇺🇾", 1998, 90, 85, 86, 84, 82, 86, Foot.RIGHT, "Engine Room", "Modern"),
        FootballPlayer("bruno", "Fernandes", "Bruno Miguel Fernandes", 8, 88, Position.MF, "Portugal", "POR", "🇵🇹", 1994, 77, 87, 92, 85, 67, 75, Foot.RIGHT, "Chance Creator", "Modern"),
        FootballPlayer("socrates", "Sócrates", "Sócrates Brasileiro Sampaio", 8, 90, Position.MF, "Brazil", "BRA", "🇧🇷", 1954, 78, 88, 93, 90, 60, 84, Foot.RIGHT, "Backheel Doctor", "Classic"),
        FootballPlayer("laudrup", "Laudrup", "Michael Laudrup", 10, 90, Position.MF, "Denmark", "DEN", "🇩🇰", 1964, 86, 83, 94, 93, 46, 72, Foot.RIGHT, "No-Look Pass", "Golden"),

        // ==================== DEFENDERS (DF) ====================
        FootballPlayer("beckenbauer", "Beckenbauer", "Franz Anton Beckenbauer", 5, 93, Position.DF, "Germany", "GER", "🇩🇪", 1945, 84, 76, 90, 86, 94, 86, Foot.RIGHT, "Der Kaiser", "Classic"),
        FootballPlayer("maldini", "Maldini", "Paolo Cesare Maldini", 3, 94, Position.DF, "Italy", "ITA", "🇮🇹", 1968, 88, 56, 78, 76, 96, 86, Foot.LEFT, "Il Capitano", "Golden"),
        FootballPlayer("baresi", "Baresi", "Franco Baresi", 6, 93, Position.DF, "Italy", "ITA", "🇮🇹", 1960, 82, 54, 82, 76, 96, 86, Foot.RIGHT, "Sweeper Icon", "Golden"),
        FootballPlayer("cafu", "Cafu", "Marcos Evangelista de Morais", 2, 92, Position.DF, "Brazil", "BRA", "🇧🇷", 1970, 94, 68, 84, 85, 89, 86, Foot.RIGHT, "Il Pendolino", "Golden"),
        FootballPlayer("rcarlos", "Roberto Carlos", "Roberto Carlos da Silva", 3, 92, Position.DF, "Brazil", "BRA", "🇧🇷", 1973, 96, 88, 83, 84, 87, 89, Foot.LEFT, "Rocket Left", "Golden"),
        FootballPlayer("nesta", "Nesta", "Alessandro Nesta", 13, 91, Position.DF, "Italy", "ITA", "🇮🇹", 1976, 84, 48, 72, 72, 95, 88, Foot.RIGHT, "Elegant Wall", "Golden"),
        FootballPlayer("cannavaro", "Cannavaro", "Fabio Cannavaro", 5, 91, Position.DF, "Italy", "ITA", "🇮🇹", 1973, 85, 50, 70, 72, 95, 89, Foot.RIGHT, "Berlin Wall", "Golden"),
        FootballPlayer("ramos", "Sergio Ramos", "Sergio Ramos García", 4, 91, Position.DF, "Spain", "ESP", "🇪🇸", 1986, 84, 72, 79, 77, 92, 90, Foot.RIGHT, "92:48 Clutch", "Modern"),
        FootballPlayer("vandijk", "Van Dijk", "Virgil van Dijk", 4, 91, Position.DF, "Netherlands", "NED", "🇳🇱", 1991, 83, 62, 77, 74, 94, 93, Foot.RIGHT, "Colossus CB", "Modern"),
        FootballPlayer("puyol", "Puyol", "Carles Puyol Saforcada", 5, 90, Position.DF, "Spain", "ESP", "🇪🇸", 1978, 80, 52, 70, 69, 94, 92, Foot.RIGHT, "Lionheart", "Golden"),
        FootballPlayer("lahm", "Lahm", "Philipp Lahm", 21, 90, Position.DF, "Germany", "GER", "🇩🇪", 1983, 86, 62, 87, 86, 92, 74, Foot.RIGHT, "Mr. Zero Cards", "Modern"),
        FootballPlayer("zanetti", "Zanetti", "Javier Adelmar Zanetti", 4, 90, Position.DF, "Argentina", "ARG", "🇦🇷", 1973, 89, 64, 83, 84, 91, 88, Foot.RIGHT, "Il Tractor", "Golden"),
        FootballPlayer("danialves", "Dani Alves", "Daniel Alves da Silva", 2, 90, Position.DF, "Brazil", "BRA", "🇧🇷", 1983, 91, 74, 87, 88, 84, 79, Foot.RIGHT, "Trophy King", "Modern"),
        FootballPlayer("marcelo", "Marcelo", "Marcelo Vieira da Silva", 12, 89, Position.DF, "Brazil", "BRA", "🇧🇷", 1988, 88, 74, 86, 91, 82, 80, Foot.LEFT, "Playmaker LB", "Modern"),
        FootballPlayer("ferdinand", "Ferdinand", "Rio Gavin Ferdinand", 5, 89, Position.DF, "England", "ENG", "🏴󠁧󠁢󠁥󠁮󠁧󠁿", 1978, 83, 52, 76, 73, 92, 88, Foot.RIGHT, "Rolls-Royce CB", "Golden"),
        FootballPlayer("terry", "John Terry", "John George Terry", 26, 89, Position.DF, "England", "ENG", "🏴󠁧󠁢󠁥󠁮󠁧󠁿", 1980, 74, 58, 70, 67, 93, 91, Foot.RIGHT, "Fearless Skipper", "Golden"),
        FootballPlayer("ashleycole", "Ashley Cole", "Ashley Cole", 3, 89, Position.DF, "England", "ENG", "🏴󠁧󠁢󠁥󠁮󠁧󠁿", 1980, 91, 60, 79, 80, 90, 81, Foot.LEFT, "Lockdown LB", "Golden"),
        FootballPlayer("passarella", "Passarella", "Daniel Alberto Passarella", 6, 90, Position.DF, "Argentina", "ARG", "🇦🇷", 1953, 80, 78, 80, 78, 92, 88, Foot.LEFT, "El Gran Capitán", "Classic"),
        FootballPlayer("moore", "Bobby Moore", "Robert Frederick Moore", 6, 90, Position.DF, "England", "ENG", "🏴󠁧󠁢󠁥󠁮󠁧󠁿", 1941, 78, 60, 84, 78, 94, 85, Foot.RIGHT, "66 Legend", "Classic"),
        FootballPlayer("hierro", "Hierro", "Fernando Ruiz Hierro", 4, 89, Position.DF, "Spain", "ESP", "🇪🇸", 1968, 76, 76, 83, 74, 91, 88, Foot.RIGHT, "Scoring CB", "Golden"),
        FootballPlayer("desailly", "Desailly", "Marcel Desailly", 8, 89, Position.DF, "France", "FRA", "🇫🇷", 1968, 84, 58, 72, 72, 92, 92, Foot.RIGHT, "The Rock", "Golden"),
        FootballPlayer("thuram", "Thuram", "Lilian Thuram", 15, 89, Position.DF, "France", "FRA", "🇫🇷", 1972, 89, 55, 76, 76, 92, 89, Foot.RIGHT, "Iron RB", "Golden"),
        FootballPlayer("hakimi", "Hakimi", "Achraf Hakimi", 2, 87, Position.DF, "Morocco", "MAR", "🇲🇦", 1998, 96, 76, 82, 84, 81, 80, Foot.RIGHT, "Atlas Rocket", "Modern"),
        FootballPlayer("saliba", "Saliba", "William Saliba", 2, 88, Position.DF, "France", "FRA", "🇫🇷", 2001, 84, 50, 76, 75, 90, 88, Foot.RIGHT, "Calm Titan", "Modern"),
        FootballPlayer("rudiger", "Rüdiger", "Antonio Rüdiger", 22, 88, Position.DF, "Germany", "GER", "🇩🇪", 1993, 86, 62, 74, 72, 89, 91, Foot.RIGHT, "Relentless CB", "Modern"),
        FootballPlayer("dias", "Rúben Dias", "Rúben dos Santos Dias", 3, 88, Position.DF, "Portugal", "POR", "🇵🇹", 1997, 75, 48, 74, 71, 91, 89, Foot.RIGHT, "Leader CB", "Modern"),
        FootballPlayer("koeman", "Koeman", "Ronald Koeman", 4, 90, Position.DF, "Netherlands", "NED", "🇳🇱", 1963, 76, 88, 89, 77, 89, 88, Foot.RIGHT, "Free-Kick CB", "Golden"),
        FootballPlayer("vidic", "Vidić", "Nemanja Vidić", 15, 89, Position.DF, "Serbia", "SRB", "🇷🇸", 1981, 77, 56, 66, 64, 93, 93, Foot.RIGHT, "Steel Defender", "Golden"),

        // ==================== GOALKEEPERS (GK) ====================
        FootballPlayer("yashin", "Yashin", "Lev Ivanovich Yashin", 1, 94, Position.GK, "Russia", "RUS", "🇷🇺", 1929, 74, 48, 78, 72, 95, 92, Foot.RIGHT, "Black Spider", "Classic"),
        FootballPlayer("buffon", "Buffon", "Gianluigi Buffon", 1, 93, Position.GK, "Italy", "ITA", "🇮🇹", 1978, 68, 42, 76, 68, 94, 90, Foot.RIGHT, "Superman GK", "Golden"),
        FootballPlayer("neuer", "Neuer", "Manuel Peter Neuer", 1, 93, Position.GK, "Germany", "GER", "🇩🇪", 1986, 72, 52, 90, 76, 93, 92, Foot.RIGHT, "Sweeper Keeper", "Modern"),
        FootballPlayer("casillas", "Casillas", "Iker Casillas Fernández", 1, 92, Position.GK, "Spain", "ESP", "🇪🇸", 1981, 74, 40, 75, 70, 93, 84, Foot.LEFT, "San Iker", "Golden"),
        FootballPlayer("zoff", "Dino Zoff", "Dino Zoff", 1, 91, Position.GK, "Italy", "ITA", "🇮🇹", 1942, 62, 40, 74, 65, 93, 88, Foot.RIGHT, "Timeless #1", "Classic"),
        FootballPlayer("banks", "Gordon Banks", "Gordon Banks", 1, 91, Position.GK, "England", "ENG", "🏴󠁧󠁢󠁥󠁮󠁧󠁿", 1937, 68, 40, 72, 66, 93, 86, Foot.RIGHT, "Save of Century", "Classic"),
        FootballPlayer("schmeichel", "Schmeichel", "Peter Bolesław Schmeichel", 1, 91, Position.GK, "Denmark", "DEN", "🇩🇰", 1963, 70, 46, 79, 68, 92, 94, Foot.RIGHT, "Great Dane", "Golden"),
        FootballPlayer("kahn", "Oliver Kahn", "Oliver Rolf Kahn", 1, 91, Position.GK, "Germany", "GER", "🇩🇪", 1969, 68, 42, 72, 66, 92, 93, Foot.RIGHT, "Der Titan", "Golden"),
        FootballPlayer("courtois", "Courtois", "Thibaut Nicolas Courtois", 1, 90, Position.GK, "Belgium", "BEL", "🇧🇪", 1992, 64, 42, 76, 65, 92, 91, Foot.LEFT, "Giant Reach", "Modern"),
        FootballPlayer("alisson", "Alisson", "Alisson Ramses Becker", 1, 90, Position.GK, "Brazil", "BRA", "🇧🇷", 1992, 70, 46, 86, 72, 90, 89, Foot.RIGHT, "1v1 Specialist", "Modern"),
        FootballPlayer("cech", "Petr Čech", "Petr Čech", 1, 90, Position.GK, "Czechia", "CZE", "🇨🇿", 1982, 66, 40, 74, 64, 92, 90, Foot.LEFT, "Helmet Shield", "Golden"),
        FootballPlayer("vandersar", "Van der Sar", "Edwin van der Sar", 1, 90, Position.GK, "Netherlands", "NED", "🇳🇱", 1970, 66, 42, 83, 69, 91, 88, Foot.RIGHT, "Ice Cool GK", "Golden"),
        FootballPlayer("dida", "Dida", "Nélson de Jesus Silva", 1, 89, Position.GK, "Brazil", "BRA", "🇧🇷", 1973, 68, 40, 73, 66, 90, 89, Foot.RIGHT, "Penalty Stopper", "Golden"),
        FootballPlayer("ederson", "Ederson", "Ederson Santana de Moraes", 31, 88, Position.GK, "Brazil", "BRA", "🇧🇷", 1993, 72, 55, 94, 78, 87, 88, Foot.LEFT, "Laser Kick", "Modern"),
        FootballPlayer("oblak", "Oblak", "Jan Oblak", 13, 89, Position.GK, "Slovenia", "SVN", "🇸🇮", 1993, 62, 38, 74, 63, 91, 88, Foot.RIGHT, "Brick Wall", "Modern"),
        FootballPlayer("emimartinez", "E. Martínez", "Emiliano Martínez", 23, 88, Position.GK, "Argentina", "ARG", "🇦🇷", 1992, 66, 44, 80, 68, 89, 90, Foot.RIGHT, "Dibu Clutch", "Modern"),
        FootballPlayer("terstegen", "Ter Stegen", "Marc-André ter Stegen", 1, 88, Position.GK, "Germany", "GER", "🇩🇪", 1992, 66, 42, 88, 72, 89, 86, Foot.RIGHT, "Reflex Ace", "Modern"),
        FootballPlayer("donnarumma", "Donnarumma", "Gianluigi Donnarumma", 99, 88, Position.GK, "Italy", "ITA", "🇮🇹", 1999, 66, 40, 74, 66, 90, 91, Foot.RIGHT, "Euro Hero", "Modern"),
    ).map { p ->
        // Ensure Cameroon emoji is proper flag
        if (p.flag == "CM") p.copy(flag = "🇨🇲") else p
    }.sortedByDescending { it.rating }

    val totalCount: Int get() = allPlayers.size

    fun byId(id: String): FootballPlayer? = allPlayers.find { it.id == id }

    fun byPosition(position: Position): List<FootballPlayer> = allPlayers.filter { it.position == position }

    fun generateDraftOptions(
        neededPosition: Position,
        alreadyPickedIds: Set<String>,
        count: Int = 5,
    ): List<FootballPlayer> {
        val availablePos = allPlayers.filter { it.position == neededPosition && it.id !in alreadyPickedIds }
        val pool = if (availablePos.size >= count) availablePos else allPlayers.filter { it.id !in alreadyPickedIds }
        return pool.shuffled(Random(System.nanoTime())).take(count).sortedByDescending { it.rating }
    }

    fun buildAutoSquad(
        name: String,
        formation: Formation = Formation.F433,
        excludeIds: Set<String> = emptySet(),
        powerBias: Float = 0.85f, // 0..1 controls how strong CPU squad is
    ): Squad {
        val used = excludeIds.toMutableSet()
        val starters = mutableListOf<FootballPlayer>()
        for (pos in formation.slotPositions()) {
            val candidates = allPlayers.filter { it.position == pos && it.id !in used }
                .sortedByDescending { it.rating }
            if (candidates.isEmpty()) continue
            val maxIdx = ((1f - powerBias * 0.78f) * candidates.size).toInt().coerceIn(3, candidates.size)
            val pickPool = candidates.take(maxIdx.coerceAtLeast(3))
            val chosen = pickPool.random()
            starters.add(chosen)
            used.add(chosen.id)
        }
        // Pick 5 bench players
        val benchPool = allPlayers.filter { it.id !in used }.sortedByDescending { it.rating }.take(28).shuffled()
        val bench = benchPool.take(5)
        return Squad(
            name = name,
            starters = starters,
            bench = bench,
            formation = formation,
            captainId = starters.maxByOrNull { it.rating }?.id,
        )
    }

    fun buildLegendaryXI(): Squad {
        val starterIds = listOf(
            "buffon",
            "rcarlos", "maldini", "beckenbauer", "cafu",
            "zidane", "maradona", "cruyff",
            "ronaldinho", "r9", "messi",
        )
        val benchIds = listOf("pele", "cr7", "mbappe", "xavi", "neuer")
        val starters = starterIds.mapNotNull { byId(it) }
        val bench = benchIds.mapNotNull { byId(it) }
        return Squad(
            name = "Roohu Legends XI",
            starters = starters,
            bench = bench,
            formation = Formation.F433,
            captainId = "messi",
        )
    }

    val cpuClubNames = listOf(
        "Apex Galácticos",
        "Emerald Titans",
        "Velvet Icons",
        "Nova Strikers",
        "Obsidian FC",
        "Crown United",
        "Valkyrie XI",
        "Aurora Kings",
    )
}
