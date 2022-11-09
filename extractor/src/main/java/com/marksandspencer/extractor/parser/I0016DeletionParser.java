package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.FilteredProductPack;
import com.marksandspencer.helper.product.ParserUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class I0016DeletionParser {



    public List<String> parse(final I0016Message i0016Message) {
        final List<I0016Message.Article> messageArticles = ParserUtils.getArticlesFromI0016Message(i0016Message);
        return parseArticlesForProductIdsToDelete(messageArticles);
    }

    private List<String> parseArticlesForProductIdsToDelete(final List<I0016Message.Article> articles) {
        return articles.stream()
                .filter(article -> isArticleToDelete(article))
                .map(article -> article.getArticleNo())
                .collect(Collectors.toList());
    }

    private boolean isArticleToDelete(final I0016Message.Article article) {
        FilteredProductPack.FilteredIdWithReason filteredIdWithReason = new FilteredProductPack.FilteredIdWithReason();
        return ParserUtils.articleShouldBeDeleted(article, filteredIdWithReason);
    }

}
