package org.example.service;

import org.example.model.*;
import org.example.services.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class ServicesFacadeImpl implements IServicesFacade {

    private final IArtistService artistService;
    private final IArtistSpectacleService artistSpectacleService;
    private final IBuyerService buyerService;
    private final IChatServices chatServices;
    private final ISpectacleService spectacleService;
    private final ITicketSaleService ticketSaleService;
    private final ITicketService ticketService;
    private final IGameService gameService;

    public ServicesFacadeImpl(IArtistService artistService,
                              IArtistSpectacleService artistSpectacleService,
                              IBuyerService buyerService,
                              IChatServices chatServices,
                              ISpectacleService spectacleService,
                              ITicketSaleService ticketSaleService,
                              ITicketService ticketService,
                              IGameService gameService) {
        this.artistService = artistService;
        this.artistSpectacleService = artistSpectacleService;
        this.buyerService = buyerService;
        this.chatServices = chatServices;
        this.spectacleService = spectacleService;
        this.ticketSaleService = ticketSaleService;
        this.ticketService = ticketService;
        this.gameService = gameService;
    }

    @Override
    public List<Artist> getAllArtists() {
        return artistService.getAllArtists();
    }

    @Override
    public void addArtist(String name) {
        artistService.addArtist(name);
    }

    @Override
    public void updateArtist(Artist artist) {
        artistService.updateArtist(artist);
    }

    @Override
    public void deleteArtist(Long id) {
        artistService.deleteArtist(id);
    }

    @Override
    public Optional<Artist> getArtistById(Long id) {
        return artistService.getArtistById(id);
    }

    @Override
    public List<ArtistSpectacle> getAllArtistSpectacles() {
        return artistSpectacleService.getAllArtistSpectacles();
    }

    @Override
    public void addArtistSpectacle(Long artistId, Long spectacleId) {
        artistSpectacleService.addArtistSpectacle(artistId, spectacleId);
    }

    @Override
    public void deleteArtistSpectacle(Long id) {
        artistSpectacleService.deleteArtistSpectacle(id);
    }

    @Override
    public Optional<ArtistSpectacle> getArtistSpectacleById(Long id) {
        return artistSpectacleService.getArtistSpectacleById(id);
    }

    @Override
    public List<ArtistSpectacle> getArtistSpectacleByArtistId(Long artistId) {
        return artistSpectacleService.getArtistSpectacleByArtistId(artistId);
    }

    @Override
    public List<ArtistSpectacle> getArtistSpectacleBySpectacleId(Long spectacleId) {
        return artistSpectacleService.getArtistSpectacleBySpectacleId(spectacleId);
    }

    @Override
    public void deleteByArtistAndSpectacle(Long artistId, Long spectacleId) {
        artistSpectacleService.deleteByArtistAndSpectacle(artistId, spectacleId);
    }

    @Override
    public boolean existsRelationBetweenArtistAndSpectacle(Long artistId, Long spectacleId) {
        return artistSpectacleService.existsRelationBetweenArtistAndSpectacle(artistId, spectacleId);
    }


    @Override
    public Buyer getOrCreateBuyer(String email, String name) {
        return buyerService.getOrCreateBuyer(email, name);
    }

    @Override
    public Optional<Buyer> getBuyerById(Long id) {
        return buyerService.getBuyerById(id);
    }

    @Override
    public Optional<Buyer> getBuyerByEmail(String email) {
        return buyerService.getBuyerByEmail(email);
    }

    @Override
    public List<Buyer> getAllBuyers() {
        return buyerService.getAllBuyers();
    }

    @Override
    public void deleteBuyer(Long id) {
        buyerService.deleteBuyer(id);
    }

    @Override
    public void login(User user, IChatObserver client) throws ChatException {
        chatServices.login(user, client);
    }

    @Override
    public void sendMessage(Message message) throws ChatException {
        chatServices.sendMessage(message);
    }

    @Override
    public void logout(User user, IChatObserver client) throws ChatException {
        chatServices.logout(user, client);
    }

    @Override
    public User[] getLoggedFriends(User user) throws ChatException {
        return chatServices.getLoggedFriends(user);
    }

    @Override
    public void domainDataChanged(String entityType) throws ChatException {
        chatServices.domainDataChanged(entityType);
    }

    @Override
    public List<Spectacle> getAllSpectacles() {
        return spectacleService.getAllSpectacles();
    }

    @Override
    public void addSpectacle(String name, LocalDateTime date, int duration, int capacity, String location) {
        spectacleService.addSpectacle(name, date, duration, capacity, location);
    }

    @Override
    public void updateSpectacle(Spectacle spectacle) {
        spectacleService.updateSpectacle(spectacle);
    }

    @Override
    public void deleteSpectacle(Long id) {
        spectacleService.deleteSpectacle(id);
    }

    @Override
    public Optional<Spectacle> getSpectacleById(Long id) {
        return spectacleService.getSpectacleById(id);
    }

    @Override
    public List<TicketSale> getTicketSalesByBuyer(Long buyerId) {
        return ticketSaleService.getTicketSalesByBuyer(buyerId);
    }

    @Override
    public List<TicketSale> getAllTicketSales() {
        return ticketSaleService.getAllTicketSales();
    }

    @Override
    public TicketSale sellTicket(Long spectacleId, String buyerEmail, int seats) {
        return ticketSaleService.sellTicket(spectacleId, buyerEmail, seats);
    }

    @Override
    public void increaseTicketSeats(Long ticketSaleId, int extraSeats) {
        ticketSaleService.increaseTicketSeats(ticketSaleId, extraSeats);
    }

    @Override
    public int getSoldSeatsForSpectacle(Long spectacleId) {
        return ticketSaleService.getSoldSeatsForSpectacle(spectacleId);
    }

    @Override
    public List<Ticket> getAllTickets() {
        return ticketService.getAllTickets();
    }

    @Override
    public void addTicket(double price, Long spectacleId) {
        ticketService.addTicket(price, spectacleId);
    }

    @Override
    public void updateTicket(Ticket ticket) {
        ticketService.updateTicket(ticket);
    }

    @Override
    public void deleteTicket(Long id) {
        ticketService.deleteTicket(id);
    }

    @Override
    public Optional<Ticket> getTicketById(Long id) {
        return ticketService.getTicketById(id);
    }

    @Override
    public List<Ticket> getTicketsBySpectacleId(Long spectacleId) {
        return ticketService.getTicketsBySpectacleId(spectacleId);
    }

    // ==================== IGameService Delegation ====================

    @Override
    public GameSession startGame(String username) throws ChatException {
        return gameService.startGame(username);
    }

    @Override
    public GameSession choosePosition(Long sessionId, int row, int col) throws ChatException {
        return gameService.choosePosition(sessionId, row, col);
    }

    @Override
    public GameSession finishGame(Long sessionId) throws ChatException {
        return gameService.finishGame(sessionId);
    }

    @Override
    public List<GameSession> getRanking() throws ChatException {
        return gameService.getRanking();
    }

    @Override
    public List<GameSession> getFinishedGamesForUser(String username) throws ChatException {
        return gameService.getFinishedGamesForUser(username);
    }

    @Override
    public Optional<GameSession> getCurrentGame(String username) throws ChatException {
        return gameService.getCurrentGame(username);
    }

    @Override
    public List<GameMove> getGameMoves(Long sessionId) throws ChatException {
        return gameService.getGameMoves(sessionId);
    }

    @Override
    public Optional<GameConfiguration> getConfiguration(Long configurationId) throws ChatException {
        return gameService.getConfiguration(configurationId);
    }

    @Override
    public List<GameConfigurationCell> getConfigurationCells(Long configurationId) throws ChatException {
        return gameService.getConfigurationCells(configurationId);
    }

    @Override
    public GameConfigurationCell modifyConfigurationCell(Long cellId, String newCellType) throws ChatException {
        return gameService.modifyConfigurationCell(cellId, newCellType);
    }
}
