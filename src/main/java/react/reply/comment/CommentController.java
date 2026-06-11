package react.reply.comment;

import java.util.HashMap;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import react.reply.user.UserEntity;
import react.reply.util.PageMaker;
import react.reply.util.PageVO;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {
	private final CommentService commentService;

	@GetMapping("/{parent_no}")
	public PageMaker list(@PathVariable int parent_no, PageVO vo) {
		return commentService.createPage(parent_no, vo);
	}
	
	@PostMapping("/{parent_no}")
	public Map<String, Object> regist(@PathVariable int parent_no, @RequestBody Map map) {
		return commentService.regist(parent_no,map);
	}
	
	@DeleteMapping("/{no}")
	public Map delete(@PathVariable int no, PageVO vo) {
		return commentService.delete(no, vo);
	}
	
	@DeleteMapping("/all/{parent_no}")
	public Map deleteAll(@PathVariable int parent_no, PageVO vo) {
		return commentService.deleteAll(parent_no, vo);
	}
}
