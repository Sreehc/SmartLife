package com.smartlife.modules.chat.integration;

import com.smartlife.config.SmartLifeProperties;
import com.smartlife.modules.admin.entity.AdminChatConfigEntity;
import com.smartlife.modules.admin.mapper.AdminMapper;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * FAQ 知识库同步：把 admin_chat_config.faqText 灌入 smartlife-ai 的 ChromaDB 知识库
 * （集成设计 §4.2，约束 C8）。
 *
 * <p>流程：读取运营配置的 faqText → 按段落切分 → 先调 smartlife-ai {@code /knowledge/clear}
 * 清空旧文档（避免默认 6 篇演示文档与真实 FAQ 混检，C8）→ 再调 {@code /knowledge/add} 灌入。
 *
 * <p>由运营在后台更新 FAQ 后手动触发，或应用启动时同步（此处提供方法，调度由调用方决定）。
 */
@Service
public class KnowledgeSyncService {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeSyncService.class);

    private final AdminMapper adminMapper;
    private final RestClient restClient;

    public KnowledgeSyncService(AdminMapper adminMapper, SmartLifeProperties properties) {
        this.adminMapper = adminMapper;
        SmartLifeProperties.SmartLifeAi config = properties.getSmartlifeAi();
        this.restClient = RestClient.builder()
                .baseUrl(config.getBaseUrl())
                .build();
    }

    /**
     * 全量同步 FAQ 到 smartlife-ai 知识库。
     *
     * @return 灌入的文档条数；无 FAQ 配置时返回 0
     */
    public int syncFaq() {
        AdminChatConfigEntity config = adminMapper.findChatConfig();
        if (config == null || config.getFaqText() == null || config.getFaqText().isBlank()) {
            log.info("admin_chat_config.faqText 为空，跳过 FAQ 同步");
            return 0;
        }

        List<Map<String, String>> documents = splitFaq(config.getFaqText());
        if (documents.isEmpty()) {
            return 0;
        }

        // 1. 先清空旧 collection（C8：避免默认演示文档与真实 FAQ 混检）
        restClient.post()
                .uri("/knowledge/clear")
                .retrieve()
                .toBodilessEntity();

        // 2. 灌入真实 FAQ
        restClient.post()
                .uri("/knowledge/add")
                .body(Map.of("documents", documents))
                .retrieve()
                .toBodilessEntity();

        log.info("FAQ 同步完成，灌入 {} 段", documents.size());
        return documents.size();
    }

    /**
     * 把 faqText 按空行分段，每段作为一篇文档；首行作标题，其余作正文。
     */
    private List<Map<String, String>> splitFaq(String faqText) {
        List<Map<String, String>> documents = new ArrayList<>();
        String[] blocks = faqText.strip().split("\\n\\s*\\n");
        for (int i = 0; i < blocks.length; i++) {
            String block = blocks[i].strip();
            if (block.isEmpty()) {
                continue;
            }
            String[] lines = block.split("\\n", 2);
            String title = lines[0].strip();
            String content = lines.length > 1 ? lines[1].strip() : title;
            documents.add(Map.of("title", title.isBlank() ? "FAQ-" + (i + 1) : title, "content", content));
        }
        return documents;
    }
}
