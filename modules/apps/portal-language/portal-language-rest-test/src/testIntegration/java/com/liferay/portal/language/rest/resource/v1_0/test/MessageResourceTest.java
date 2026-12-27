/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.language.rest.resource.v1_0.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.util.FileUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.language.override.service.PLOEntryLocalService;
import com.liferay.portal.language.rest.client.dto.v1_0.Message;
import com.liferay.portal.language.rest.client.pagination.Page;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;
import com.liferay.portal.vulcan.batch.engine.VulcanBatchEngineTaskItemDelegate;
import com.liferay.portal.vulcan.pagination.Pagination;

import java.io.File;
import java.io.Serializable;

import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Properties;

import org.junit.After;
import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Thiago Buarque
 */
@RunWith(Arquillian.class)
public class MessageResourceTest extends BaseMessageResourceTestCase {

	@ClassRule
	@Rule
	public static final PermissionCheckerMethodTestRule
		permissionCheckerMethodTestRule =
			PermissionCheckerMethodTestRule.INSTANCE;

	@After
	@Override
	public void tearDown() throws Exception {
		super.tearDown();

		for (Message message : _messages) {
			_ploEntryLocalService.deletePLOEntry(
				testCompany.getCompanyId(), message.getKey(),
				message.getLanguageId());
		}
	}

	@Override
	@Test
	public void testDeleteMessage() throws Exception {
		Message message = _createMessage();

		_postMessage(message);

		messageResource.deleteMessage(
			message.getKey(), message.getLanguageId());

		Assert.assertNull(
			_ploEntryLocalService.fetchPLOEntry(
				testCompany.getCompanyId(), message.getKey(),
				message.getLanguageId()));
	}

	@Override
	@Test
	public void testGetMessage() throws Exception {
		Message message1 = _createMessage();

		_postMessage(message1);

		Message message2 = messageResource.getMessage(
			message1.getKey(), message1.getLanguageId());

		Assert.assertEquals(message1, message2);
	}

	@Override
	@Test
	public void testPostMessage() throws Exception {
		testGetMessage();
	}

	@Override
	@Test
	public void testPostMessageImport() throws Exception {
		File file = FileUtil.createTempFile("properties");

		try {
			FileUtil.write(
				file, "property-1=Property One\nproperty-2=Property Two");

			messageResource.postMessageImport(
				"en_US", null,
				HashMapBuilder.<String, File>put(
					"file", file
				).build());

			Properties properties = new Properties();

			properties.load(
				Files.newBufferedReader(
					Paths.get(file.getPath()), Charset.defaultCharset()));

			Enumeration<String> enumeration =
				(Enumeration<String>)properties.propertyNames();

			while (enumeration.hasMoreElements()) {
				String key = enumeration.nextElement();

				Message message = new Message();

				message.setKey(enumeration.nextElement());
				message.setLanguageId("en_US");
				message.setValue(properties.getProperty(key));

				_messages.add(message);
			}

			Message message1 = messageResource.getMessage(
				"property-1", "en_US");

			Assert.assertEquals("Property One", message1.getValue());

			Message message2 = messageResource.getMessage(
				"property-2", "en_US");

			Assert.assertEquals("Property Two", message2.getValue());
		}
		finally {
			FileUtil.delete(file);
		}
	}

	@Override
	@Test
	public void testPostMessagesExportPage() throws Exception {
		Message message1 = _createMessage();

		_postMessage(message1);

		Message message2 = _createMessage();

		_postMessage(message2);

		Message message3 = _createMessage();

		_postMessage(message3);

		Page<Message> messagesPage = messageResource.postMessagesExportPage(
			"en_US",
			new String[] {
				message1.getKey(), message2.getKey(), message3.getKey()
			});

		Assert.assertEquals(3, messagesPage.getTotalCount());

		List<Message> items = new ArrayList<>(messagesPage.getItems());

		Message message4 = items.get(0);

		Assert.assertEquals(message1.getValue(), message4.getValue());

		message4 = items.get(1);

		Assert.assertEquals(message2.getValue(), message4.getValue());

		message4 = items.get(2);

		Assert.assertEquals(message3.getValue(), message4.getValue());
	}

	@Override
	@Test
	public void testPutMessage() throws Exception {
		Message message1 = _createMessage();

		_postMessage(message1);

		message1.setValue(RandomTestUtil.randomString());

		messageResource.putMessage(message1);

		Message message2 = messageResource.getMessage(
			message1.getKey(), message1.getLanguageId());

		Assert.assertEquals(message1, message2);
	}

	@Test
	public void testRead() throws Exception {
		long totalCount = _getTotalCount();

		Message message = _createMessage();

		_ploEntryLocalService.addOrUpdatePLOEntry(
			null, testCompany.getCompanyId(), TestPropsValues.getUserId(),
			message.getKey(), message.getLanguageId(), message.getValue());

		_messages.add(message);

		Assert.assertEquals(totalCount + 1, _getTotalCount());
	}

	private Message _createMessage() throws Exception {
		Message message = randomMessage();

		message.setLanguageId("en_US");

		return message;
	}

	private long _getTotalCount() throws Exception {
		com.liferay.portal.vulcan.pagination.Page<?> page =
			_vulcanBatchEngineTaskItemDelegate.read(
				null, Pagination.of(1, 1), null,
				Collections.<String, Serializable>singletonMap(
					"languageId", "en_US"),
				null);

		return page.getTotalCount();
	}

	private void _postMessage(Message message) throws Exception {
		messageResource.postMessage(message);

		_messages.add(message);
	}

	private final List<Message> _messages = new ArrayList<>();

	@Inject
	private PLOEntryLocalService _ploEntryLocalService;

	@Inject(
		filter = "component.name=com.liferay.portal.language.rest.internal.resource.v1_0.MessageResourceImpl",
		type = Inject.NoType.class
	)
	private VulcanBatchEngineTaskItemDelegate<?>
		_vulcanBatchEngineTaskItemDelegate;

}