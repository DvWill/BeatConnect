package br.com.beatconnect.service;

import br.com.beatconnect.dto.CommentForm;
import br.com.beatconnect.exception.ForbiddenOperationException;
import br.com.beatconnect.exception.ResourceNotFoundException;
import br.com.beatconnect.model.BeatLike;
import br.com.beatconnect.model.Comment;
import br.com.beatconnect.model.Role;
import br.com.beatconnect.repository.BeatLikeRepository;
import br.com.beatconnect.repository.CommentRepository;
import br.com.beatconnect.util.TextSanitizer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class InteractionService {
    private final BeatLikeRepository likes;
    private final CommentRepository comments;
    private final BeatService beatService;
    private final UserService userService;

    public InteractionService(BeatLikeRepository likes, CommentRepository comments,
                              BeatService beatService, UserService userService) {
        this.likes = likes;
        this.comments = comments;
        this.beatService = beatService;
        this.userService = userService;
    }

    @Transactional
    public boolean like(UUID beatId, UUID userId) {
        if (likes.existsByUserIdAndBeatId(userId, beatId)) return false;
        BeatLike like = new BeatLike();
        like.setBeat(beatService.get(beatId));
        like.setUser(userService.get(userId));
        likes.save(like);
        return true;
    }

    @Transactional
    public void unlike(UUID beatId, UUID userId) {
        likes.findByUserIdAndBeatId(userId, beatId).ifPresent(likes::delete);
    }

    @Transactional
    public Comment comment(UUID beatId, UUID userId, CommentForm form) {
        Comment comment = new Comment();
        comment.setBeat(beatService.get(beatId));
        comment.setUser(userService.get(userId));
        comment.setContent(TextSanitizer.clean(form.getContent()));
        return comments.save(comment);
    }

    @Transactional
    public void deleteComment(UUID commentId, UUID actorId, Role role) {
        Comment comment = comments.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comentário não encontrado."));
        if (role != Role.ADMIN && !comment.getUser().getId().equals(actorId)) {
            throw new ForbiddenOperationException("Você só pode excluir seus próprios comentários.");
        }
        comments.delete(comment);
    }
}
