package react.reply.reply;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.transaction.Transactional;
import react.reply.comment.CommentRepository;
import react.reply.user.UserEntity;
import react.reply.util.PageMaker;
import react.reply.util.PageVO;

@RestController
@RequestMapping("/api/replies")
@RequiredArgsConstructor
public class ReplyController {
	private final ReplyService replyService;
	private final ReplyRepository replyRepo;
	private final CommentRepository commentRepo;
	@Value("${file.upload.path}")
	private String uploadPath;
	
	@GetMapping
	public PageMaker list(PageVO vo) {
		return replyService.list(vo);
	}
	
	@PostMapping
	public Map<String, Object> regist(@RequestParam Map map, @RequestParam(name = "file", required = false) MultipartFile file) {
		return replyService.regist(map, file);
	}
	
	@GetMapping("/{no}")
	public ReplyEntity view(@PathVariable int no, PageVO vo) {
		return replyService.view(no, vo);
	}

	@DeleteMapping("/{no}")
	public Map<String, Object> delete(@PathVariable int no) {
		return replyService.delete(no);
	}
	
	@GetMapping("/form/{no}")
	public ReplyEntity edit(@PathVariable int no, PageVO vo) {
		return replyService.edit(no, vo);
	}

	@PatchMapping("/{no}")
	public Map<String, Object> update(@PathVariable int no,
																		@RequestParam Map map,
																		@RequestParam(name = "file", required = false) MultipartFile file) {
		return replyService.update(no, map, file);
	}
	
	@Transactional
	@PostMapping("/{no}")
	public Map<String, Object> reply(@PathVariable int no,
																	 @RequestParam Map map,
																	 @RequestParam(name = "file", required = false) MultipartFile file) {
		return replyService.reply(no, map, file);
	}
}
