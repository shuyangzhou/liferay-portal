/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.message.boards.internal.util;

import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import jakarta.mail.Message;
import jakarta.mail.internet.MimeMessage;

import java.io.ByteArrayInputStream;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.Mockito;

/**
 * @author John Zhao
 */
public class MBMailUtilTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testCollectPartContent() throws Exception {
		MBMailMessage mbMailMessage = new MBMailMessage();

		String mail = StringUtil.merge(
			new String[] {
				"Content-Type: multipart/mixed; boundary=\"boundary\"", "",
				"--boundary", "Content-Type: text/plain", "", "Before",
				"--boundary", "Content-Disposition: inline",
				"Content-Type: image/png", "", "Picture", "--boundary",
				"Content-Type: text/plain", "", "After", "--boundary--", ""
			},
			"\r\n");

		MBMailUtil.collectPartContent(
			new MimeMessage(null, new ByteArrayInputStream(mail.getBytes())),
			mbMailMessage);

		Assert.assertEquals("Before\nAfter", mbMailMessage.getBody(null));
	}

	@Test
	public void testGetCategoryId() {
		Assert.assertEquals(
			10640,
			MBMailUtil.getCategoryId(
				"<mb_message.10640.20646.1425017183884@gmail.com>"));
	}

	@Test
	public void testGetCategoryIdWithNoSurroundingChevrons() {
		Assert.assertEquals(
			10640,
			MBMailUtil.getCategoryId(
				"mb_message.10640.20646.1425017183884@events.gmail.com"));
	}

	@Test
	public void testGetMessageId() {
		Assert.assertEquals(
			20646,
			MBMailUtil.getMessageId(
				"<mb_message.10640.20646.1425017183884@gmail.com>"));
	}

	@Test
	public void testGetMessageIdWithNoSurroundingChevrons() {
		Assert.assertEquals(
			20646,
			MBMailUtil.getMessageId(
				"mb_message.10640.20646.1425017183884@events.gmail.com"));
	}

	@Test
	public void testGetParentMessageIdWithALessThanSignInTheSubject()
		throws Exception {

		Message message = Mockito.mock(Message.class);

		Mockito.when(
			message.getSubject()
		).thenReturn(
			"List<String> question"
		);

		Assert.assertEquals(-1, MBMailUtil.getParentMessageId(message));
		Assert.assertEquals(
			"List<String> question",
			MBMailUtil.getSubjectWithoutMessageId(message));
	}

	@Test
	public void testGetParentMessageIdWithTheInReplyToHeader()
		throws Exception {

		Message message = Mockito.mock(Message.class);

		Mockito.when(
			message.getHeader("In-Reply-To")
		).thenReturn(
			new String[] {"<mb_message.10640.20646.1425017183884@gmail.com>"}
		);

		Assert.assertEquals(20646, MBMailUtil.getParentMessageId(message));
	}

	@Test
	public void testGetParentMessageIdWithTheReferencesHeader()
		throws Exception {

		Message message = Mockito.mock(Message.class);

		Mockito.when(
			message.getHeader("References")
		).thenReturn(
			new String[] {"<mb_message.10640.20646.1425017183884@gmail.com>"}
		);

		Assert.assertEquals(20646, MBMailUtil.getParentMessageId(message));
	}

	@Test
	public void testGetParentMessageIdWithTheSubject() throws Exception {
		Message message = Mockito.mock(Message.class);

		Mockito.when(
			message.getSubject()
		).thenReturn(
			"Question <mb_message.10640.20646.1425017183884@example.com>"
		);

		Assert.assertEquals(20646, MBMailUtil.getParentMessageId(message));
		Assert.assertEquals(
			"Question ", MBMailUtil.getSubjectWithoutMessageId(message));
	}

	@Test
	public void testGetParentMessageWithTheInReplyToHeader() throws Exception {
		Message message = Mockito.mock(Message.class);

		Mockito.when(
			message.getHeader("In-Reply-To")
		).thenReturn(
			new String[] {"<mb_message.10640.20646.1425017183884@gmail.com>"}
		);

		Assert.assertEquals(20646, MBMailUtil.getParentMessageId(message));
	}

}