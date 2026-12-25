/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.comment.web.internal.jsonws;

import com.liferay.portal.kernel.comment.DiscussionComment;
import com.liferay.portal.kernel.json.JSON;

import java.util.Date;

/**
 * @author Adolfo Pérez
 */
@JSON(strict = true)
public class CommentJSONWS {

	public CommentJSONWS(DiscussionComment discussionComment) {
		_body = discussionComment.getBody();
		_commentId = discussionComment.getCommentId();
		_createDate = discussionComment.getCreateDate();
		_descendantCommentsCount =
			discussionComment.getDescendantCommentsCount();
		_modifiedDate = discussionComment.getModifiedDate();
		_parentCommentId = discussionComment.getParentCommentId();
		_userId = discussionComment.getUserId();
		_userName = discussionComment.getUserName();
	}

	@JSON
	public String getBody() {
		return _body;
	}

	@JSON
	public long getCommentId() {
		return _commentId;
	}

	@JSON
	public Date getCreateDate() {
		return _createDate;
	}

	@JSON
	public int getDescendantCommentsCount() {
		return _descendantCommentsCount;
	}

	@JSON
	public Date getModifiedDate() {
		return _modifiedDate;
	}

	@JSON
	public long getParentCommentId() {
		return _parentCommentId;
	}

	@JSON
	public long getUserId() {
		return _userId;
	}

	@JSON
	public String getUserName() {
		return _userName;
	}

	private final String _body;
	private final long _commentId;
	private final Date _createDate;
	private final int _descendantCommentsCount;
	private final Date _modifiedDate;
	private final long _parentCommentId;
	private final long _userId;
	private final String _userName;

}