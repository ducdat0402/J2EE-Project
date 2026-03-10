package com.predictionmarket.config;

import com.predictionmarket.model.dto.request.BetRequest;
import com.predictionmarket.model.dto.request.ChatMessageRequest;
import com.predictionmarket.model.dto.request.MarketRequest;
import com.predictionmarket.model.dto.request.StatusCommentRequest;
import com.predictionmarket.model.dto.request.StatusCreateRequest;
import com.predictionmarket.model.entity.Outcome;
import com.predictionmarket.model.entity.StatusPost;
import com.predictionmarket.model.entity.StatusReaction;
import com.predictionmarket.model.entity.User;
import com.predictionmarket.repository.OutcomeRepository;
import com.predictionmarket.repository.StatusCommentRepository;
import com.predictionmarket.repository.StatusPostRepository;
import com.predictionmarket.repository.StatusReactionRepository;
import com.predictionmarket.repository.UserRepository;
import com.predictionmarket.service.BetService;
import com.predictionmarket.service.ChatService;
import com.predictionmarket.service.MarketService;
import com.predictionmarket.service.StatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Chạy khi bật profile "seed". Tạo 20 user, 10 market (đóng 9/3/2026 12:27), tất cả user cược 10–100.
 * Chạy: --spring.profiles.active=seed
 */
@Component
@Profile("seed")
@Order(2)
@RequiredArgsConstructor
@Slf4j
public class SeedRunner implements ApplicationRunner {

    private static final LocalDateTime CLOSE_TIME = LocalDateTime.of(2026, 3, 9, 12, 27, 0);
    private static final String SEED_EMAIL_SUFFIX = "@seed.local";
    private static final String SEED_PASSWORD = "password123";
    private static final BigDecimal INITIAL_BALANCE = new BigDecimal("5000");
    private static final int NUM_USERS = 20;
    private static final int NUM_MARKETS = 10;
    private static final int BET_MIN = 10;
    private static final int BET_MAX = 100;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MarketService marketService;
    private final BetService betService;
    private final OutcomeRepository outcomeRepository;
    private final ChatService chatService;
    private final StatusService statusService;
    private final StatusPostRepository statusPostRepository;
    private final StatusReactionRepository statusReactionRepository;
    private final StatusCommentRepository statusCommentRepository;
    private final Random random = new Random(42);

    @Override
    public void run(ApplicationArguments args) {
        boolean firstTime = userRepository.findByEmail("seed1" + SEED_EMAIL_SUFFIX).isEmpty();

        List<User> users;
        if (firstTime) {
            log.info("Bắt đầu seed FULL: 20 user, 10 market, cược 10-100, đóng 9/3/2026 12:27");
            users = createUsers();
            List<Long> marketIds = createMarkets(users);
            placeBets(users, marketIds);
            log.info("Seed xong users/markets/bets: {} user, {} market.", users.size(), marketIds.size());
        } else {
            log.info("Seed users/markets/bets đã tồn tại, chỉ seed chat thế giới cho user seed.");
            users = userRepository.findAll().stream()
                    .filter(u -> u.getEmail() != null && u.getEmail().endsWith(SEED_EMAIL_SUFFIX))
                    .toList();
        }

        seedChatMessages(users);
        log.info("Seed chat thế giới xong cho {} user seed.", users.size());

        seedStatuses(users);

        seedStatusInteractions(users);
    }

    @SuppressWarnings("null")
    private List<User> createUsers() {
        List<User> users = new ArrayList<>();
        for (int i = 1; i <= NUM_USERS; i++) {
            String name = "seed" + i;
            User u = User.builder()
                    .username(name)
                    .email(name + SEED_EMAIL_SUFFIX)
                    .password(passwordEncoder.encode(SEED_PASSWORD))
                    .balance(INITIAL_BALANCE)
                    .role(User.Role.USER)
                    .build();
            User saved = userRepository.save(u);
            if (saved != null) {
                users.add(saved);
            }
        }
        return users;
    }

    private List<Long> createMarkets(List<User> users) {
        List<Long> marketIds = new ArrayList<>();
        String[] titles = {
                "Bitcoin lên 100k USD vào cuối 2026?",
                "Đội tuyển Việt Nam vô địch AFF 2026?",
                "Mưa tại Hà Nội ngày 10/3/2026?",
                "Fed giảm lãi suất trong Q2/2026?",
                "Apple ra iPhone màn hình gập 2026?",
                "Việt Nam lọt World Cup 2026?",
                "Giá vàng trên 100 triệu/lượng 2026?",
                "ChatGPT vượt 2 tỷ user 2026?",
                "Tesla Model 2 ra mắt 2026?",
                "VN-Index đạt 1.500 điểm 2026?"
        };
        for (int i = 0; i < NUM_MARKETS; i++) {
            User creator = users.get(i);
            if (creator == null) continue;
            MarketRequest req = MarketRequest.builder()
                    .title(titles[i])
                    .description("Market seed #" + (i + 1))
                    .closeTime(CLOSE_TIME)
                    .outcomes(List.of(
                            new MarketRequest.OutcomeOption("Có"),
                            new MarketRequest.OutcomeOption("Không")
                    ))
                    .build();
            var resp = marketService.create(creator.getId(), req);
            marketIds.add(resp.getId());
        }
        return marketIds;
    }

    private void placeBets(List<User> users, List<Long> marketIds) {
        int totalBets = 0;
        for (User user : users) {
            for (Long marketId : marketIds) {
                List<Outcome> outcomes = outcomeRepository.findByMarketId(marketId);
                if (outcomes.size() < 2) continue;
                int amount = BET_MIN + random.nextInt(BET_MAX - BET_MIN + 1);
                Outcome outcome = outcomes.get(random.nextInt(outcomes.size()));
                try {
                    betService.placeBet(user.getId(), BetRequest.builder()
                            .marketId(marketId)
                            .outcomeId(outcome.getId())
                            .amount(BigDecimal.valueOf(amount))
                            .build());
                    totalBets++;
                } catch (Exception e) {
                    log.debug("Bỏ qua cược user {} market {}: {}", user.getUsername(), marketId, e.getMessage());
                }
            }
        }
        log.info("Đã đặt {} cược.", totalBets);
    }

    private void seedChatMessages(List<User> users) {
        if (users.isEmpty()) {
            return;
        }

        String[] appComments = {
                "App prediction market này giao diện khá đẹp, dễ dùng.",
                "Mới thử app prediction market, trải nghiệm mượt phết.",
                "Thích cái phần tổng quan market, nhìn rất trực quan.",
                "App chạy ổn, chưa thấy bug gì lớn."
        };

        String[] marketComments = {
                "Các market seed đang khá cân, khó đoán.",
                "Market Bitcoin lên 100k USD có vẻ đang được nhiều người chọn 'Không'.",
                "Mình thấy market VN-Index 1500 khá thú vị.",
                "Đang theo dõi market đội tuyển Việt Nam vô địch AFF, nghe căng phết.",
                "Market iPhone màn hình gập nhìn hơi ảo nhưng biết đâu được."
        };

        String[] trendComments = {
                "Cảm giác xu hướng chung là mọi người chọn phương án an toàn.",
                "Mình nghiêng về kèo Bitcoin sẽ không lên được 100k USD trong 2026.",
                "Dự đoán cá nhân: Fed sẽ giảm lãi suất trong Q2/2026.",
                "Nếu phải chọn, mình cược xu hướng 'Có' cho market ChatGPT vượt 2 tỷ user.",
                "Theo mình VN-Index 1500 là hơi khó trong 2026."
        };

        for (User user : users) {
            int messageCount = 1 + random.nextInt(2); // 1 hoặc 2 tin
            for (int i = 0; i < messageCount; i++) {
                String content;
                int topic = random.nextInt(3);
                switch (topic) {
                    case 0 -> content = appComments[random.nextInt(appComments.length)];
                    case 1 -> content = marketComments[random.nextInt(marketComments.length)];
                    default -> content = trendComments[random.nextInt(trendComments.length)];
                }

                ChatMessageRequest req = new ChatMessageRequest();
                req.setContent(content);
                try {
                    chatService.send(user.getId(), req);
                } catch (Exception e) {
                    log.debug("Bỏ qua chat seed cho user {}: {}", user.getUsername(), e.getMessage());
                }
            }
        }
    }

    private void seedStatuses(List<User> users) {
        if (users.isEmpty()) {
            return;
        }

        long existingSeedStatuses = statusPostRepository.countByUserEmailEndingWith(SEED_EMAIL_SUFFIX);
        if (existingSeedStatuses > 0) {
            log.info("Đã có {} status của user seed, bỏ qua seed status.", existingSeedStatuses);
            return;
        }

        String[] marketQuestions = {
                "Mọi người nghĩ market Bitcoin lên 100k USD cuối 2026 có cửa không?",
                "Theo các bạn kèo VN-Index 1.500 điểm 2026 khả thi chứ?",
                "Market Fed giảm lãi suất Q2/2026 nên chọn Có hay Không nhỉ?",
                "Market ChatGPT vượt 2 tỷ user 2026 nghe hơi ảo, mọi người đánh giá sao?",
                "Kèo đội tuyển Việt Nam vô địch AFF 2026 có đáng cược không?"
        };

        String[] winningTips = {
                "Kinh nghiệm của mình: đừng all-in, chia vốn ra nhiều market để giảm rủi ro.",
                "Mình hay xem market nào đông người chọn rồi cân nhắc đi ngược đám đông nếu thấy hype quá.",
                "Anh em có tip nào để chọn outcome tốt không? Mình vẫn đang học cách quản lý vốn.",
                "Theo mình nên đặt cược sớm khi thông tin còn mới, nhưng vẫn phải có kỷ luật cắt lỗ.",
                "Cách mình chơi: chọn 2-3 market hiểu rõ nhất, tránh cược lan man."
        };

        String[] systemQuestions = {
                "Hệ thống tính payout/điểm thắng thua dựa trên gì vậy mọi người?",
                "Market khi nào được resolve? Ai là người quyết định outcome thắng?",
                "Có cách nào xem lịch sử giao dịch/tiền vào ra rõ hơn không?",
                "Token trong app này chỉ để chơi hay có cơ chế thưởng gì không?",
                "Nếu mình đặt cược nhầm outcome thì có huỷ được không?"
        };

        String[] misc = {
                "Giao diện app nhìn ổn, mình thích theme tối.",
                "Mọi người đang theo dõi market nào nhất?",
                "Mình thấy market seed khá hay để tập chơi trước.",
                "Có ai muốn đề xuất thêm market mới không?",
                "Mình mới tham gia, xin chào mọi người!"
        };

        for (User user : users) {
            int postCount = 1 + random.nextInt(2); // 1 hoặc 2 status
            for (int i = 0; i < postCount; i++) {
                String text;
                int topic = random.nextInt(4);
                switch (topic) {
                    case 0 -> text = marketQuestions[random.nextInt(marketQuestions.length)];
                    case 1 -> text = winningTips[random.nextInt(winningTips.length)];
                    case 2 -> text = systemQuestions[random.nextInt(systemQuestions.length)];
                    default -> text = misc[random.nextInt(misc.length)];
                }

                StatusCreateRequest req = new StatusCreateRequest();
                req.setContent(text);
                try {
                    statusService.createStatus(user.getId(), req);
                } catch (Exception e) {
                    log.debug("Bỏ qua status seed cho user {}: {}", user.getUsername(), e.getMessage());
                }
            }
        }

        log.info("Seed status xong: đã tạo status cho nhóm user seed.");
    }

    private void seedStatusInteractions(List<User> users) {
        if (users.isEmpty()) {
            return;
        }

        long existingReactions = statusReactionRepository.countByUserEmailEndingWith(SEED_EMAIL_SUFFIX);
        long existingComments = statusCommentRepository.countByUserEmailEndingWith(SEED_EMAIL_SUFFIX);
        if (existingReactions > 0 || existingComments > 0) {
            log.info("Đã có tương tác status (reactions={}, comments={}) của user seed, bỏ qua seed tương tác.", existingReactions, existingComments);
            return;
        }

        List<StatusPost> statuses = statusPostRepository.findAll();
        if (statuses.isEmpty()) {
            log.info("Không có status nào để seed tương tác.");
            return;
        }

        String[] commentTemplates = {
                "Mình cũng đang phân vân giống bạn.",
                "Theo mình thì kèo này khá khó đoán, nên chia vốn ra.",
                "Cảm ơn bạn chia sẻ, mình học được thêm.",
                "Nếu có thêm dữ liệu/nguồn thì ngon hơn.",
                "Quan điểm hay đó, nhưng mình nghĩ ngược lại một chút.",
                "Đồng ý! Market này đáng để theo dõi.",
                "Mình mới chơi, đọc thấy hữu ích."
        };

        // Mỗi status: một nhóm user seed sẽ like/dislike + vài comment.
        for (StatusPost status : statuses) {
            if (status == null) continue;

            // Reactions: 6-14 user phản ứng
            int reactors = Math.min(users.size(), 6 + random.nextInt(9));
            for (int i = 0; i < reactors; i++) {
                User u = users.get(random.nextInt(users.size()));
                if (u == null) continue;
                StatusReaction.ReactionType type = random.nextBoolean()
                        ? StatusReaction.ReactionType.LIKE
                        : StatusReaction.ReactionType.DISLIKE;
                try {
                    statusService.react(u.getId(), status.getId(), type);
                } catch (Exception e) {
                    log.debug("Bỏ qua reaction seed user {} status {}: {}", u.getUsername(), status.getId(), e.getMessage());
                }
            }

            // Comments: 0-3 comment
            int comments = random.nextInt(4);
            for (int i = 0; i < comments; i++) {
                User u = users.get(random.nextInt(users.size()));
                if (u == null) continue;
                String text = commentTemplates[random.nextInt(commentTemplates.length)];
                StatusCommentRequest req = new StatusCommentRequest();
                req.setContent(text);
                try {
                    statusService.addComment(u.getId(), status.getId(), req);
                } catch (Exception e) {
                    log.debug("Bỏ qua comment seed user {} status {}: {}", u.getUsername(), status.getId(), e.getMessage());
                }
            }
        }

        log.info("Seed tương tác status xong (like/dislike + bình luận) cho nhóm user seed.");
    }
}
