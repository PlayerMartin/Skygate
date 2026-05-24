package cz.muni.fi.pa165.gameservice.web;

import cz.muni.fi.pa165.gameservice.config.TokenHolder;
import cz.muni.fi.pa165.gameservice.game.GameLoop;
import cz.muni.fi.pa165.gameservice.game.GameState;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/game")
public class GameController {

    private final GameLoop gameLoop;
    private final TokenHolder tokenHolder;

    public GameController(GameLoop gameLoop, TokenHolder tokenHolder) {
        this.gameLoop = gameLoop;
        this.tokenHolder = tokenHolder;
    }

    @PostMapping("/start")
    public GameState start(@RegisteredOAuth2AuthorizedClient("muni") OAuth2AuthorizedClient client,
                           @RequestParam(defaultValue = "60") int timeScale) {
        tokenHolder.setToken(client.getAccessToken().getTokenValue());
        gameLoop.start(timeScale);
        return gameLoop.getState();
    }

    @PostMapping("/stop")
    public GameState stop() {
        gameLoop.stop();
        return gameLoop.getState();
    }

    @GetMapping("/state")
    public GameState state(@RegisteredOAuth2AuthorizedClient("muni") OAuth2AuthorizedClient client) {
        tokenHolder.setToken(client.getAccessToken().getTokenValue());
        return gameLoop.getState();
    }
}
