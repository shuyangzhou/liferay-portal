/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.processor;

import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.source.formatter.SourceFormatter;
import com.liferay.source.formatter.SourceFormatterArgs;
import com.liferay.source.formatter.SourceFormatterMessage;
import com.liferay.source.formatter.util.SourceFormatterUtil;

import java.io.File;

import java.lang.reflect.Field;

import java.net.URL;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

import org.apache.commons.io.FileUtils;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * @author Shuyang Zhou
 */
public class BrokenPathCheckTest {

	@Before
	public void setUp() throws Exception {
		_gitTopLevelFolderField = SourceFormatterUtil.class.getDeclaredField(
			"_gitTopLevelFolder");

		_gitTopLevelFolderField.setAccessible(true);

		_gitTopLevelFolder = _gitTopLevelFolderField.get(null);

		_gitTopLevelFolderField.set(null, null);

		_rootDir = temporaryFolder.getRoot();

		_rootDir = _rootDir.getCanonicalFile();

		ClassLoader classLoader = BrokenPathCheckTest.class.getClassLoader();

		URL url = classLoader.getResource(
			"com/liferay/source/formatter/dependencies/brokenpath");

		File dependenciesDir = new File(url.toURI());

		String dependenciesDirName = dependenciesDir.getPath();

		Collection<File> files = FileUtils.listFiles(
			dependenciesDir, null, true);

		for (File file : files) {
			String fileName = file.getPath();

			fileName = fileName.substring(dependenciesDirName.length() + 1);

			FileUtils.copyFile(
				file,
				new File(_rootDir, StringUtil.replace(fileName, ".test", ".")));
		}

		_executeGitCommand("init", "--quiet");
		_executeGitCommand("add", "--all", "--force");
	}

	@After
	public void tearDown() throws Exception {
		_gitTopLevelFolderField.set(null, _gitTopLevelFolder);
	}

	@Test
	public void testNonportalSource() throws Exception {
		_test();
	}

	@Test
	public void testPortalSource() throws Exception {
		File portalImplDir = new File(_rootDir, "portal-impl");

		Assert.assertTrue(portalImplDir.mkdir());

		String editFirstPageMessage =
			"Page \"/edit_first.jsp\" does not exist in " +
				"\"modules/apps/first/first-web\"";
		String firstPortletFileName =
			_FIRST_WEB_DIR_NAME +
				"/java/com/liferay/first/web/internal/portlet/FirstPortlet." +
					"java";
		String firstViewFileName =
			_FIRST_WEB_DIR_NAME + "/resources/META-INF/resources/view.jsp";
		String secondActionDirName =
			"modules/apps/second/second-web/src/main/java/com/liferay/second" +
				"/web/internal/portlet/action";

		_test(
			_getMessage(
				firstPortletFileName, 21,
				"File \"/o/third-web/js/main.js\" does not exist in any " +
					"module"),
			_getMessage(
				firstPortletFileName, 23,
				"File \"/icons/missing.png\" does not exist in " +
					"\"modules/apps/first/first-web\""),
			_getMessage(
				firstViewFileName, 12,
				"Page \"/missing_init.jspf\" does not exist"),
			_getMessage(
				firstViewFileName, 16,
				"MVC command name \"/first/missing_first\" is not registered"),
			_getMessage(
				firstViewFileName, 20, "Page \"/missing.jsp\" does not exist"),
			_getMessage(
				firstViewFileName, 22,
				"Page \"/first_only.jsp\" does not exist in \"portal-web\", " +
					"set \"servletContext\""),
			_getMessage(
				secondActionDirName + "/EditFirstMVCActionCommand.java", 37,
				editFirstPageMessage),
			_getMessage(
				secondActionDirName + "/EditFirstMVCRenderCommand.java", 37,
				"Page \"/view_missing.jsp\" does not exist"),
			_getMessage(
				secondActionDirName + "/EditFirstMVCRenderCommand.java", 40,
				editFirstPageMessage),
			_getMessage(
				secondActionDirName + "/EditSecondMVCRenderCommand.java", 35,
				"Page \"/edit_first.jsp\" is not below the template path " +
					"\"/second/\""),
			_getMessage(
				secondActionDirName + "/IncludeFirstMVCActionCommand.java", 33,
				"Page \"/first_only.jsp\" does not exist in " +
					"\"modules/apps/second/second-web\""));
	}

	@Rule
	public TemporaryFolder temporaryFolder = new TemporaryFolder();

	private void _executeGitCommand(String... args) throws Exception {
		ProcessBuilder processBuilder = new ProcessBuilder("git");

		Collections.addAll(processBuilder.command(), args);

		processBuilder.directory(_rootDir);
		processBuilder.inheritIO();

		Process process = processBuilder.start();

		Assert.assertEquals(0, process.waitFor());
	}

	private String _getMessage(
		String fileName, int lineNumber, String message) {

		return StringBundler.concat(fileName, ":", lineNumber, " ", message);
	}

	private void _test(String... expectedMessages) throws Exception {
		SourceFormatterArgs sourceFormatterArgs = new SourceFormatterArgs();

		sourceFormatterArgs.setAutoFix(false);
		sourceFormatterArgs.setBaseDirName(_rootDir.getPath());
		sourceFormatterArgs.setCheckNames(
			Collections.singletonList("BrokenPathCheck"));
		sourceFormatterArgs.setFailOnAutoFix(false);
		sourceFormatterArgs.setFailOnHasWarning(false);
		sourceFormatterArgs.setMaxDirLevel(1);
		sourceFormatterArgs.setPrintErrors(false);

		SourceFormatter sourceFormatter = new SourceFormatter(
			sourceFormatterArgs);

		sourceFormatter.format();

		Set<String> messages = new TreeSet<>();
		String rootDirName = _rootDir.getPath();

		for (SourceFormatterMessage sourceFormatterMessage :
				sourceFormatter.getSourceFormatterMessages()) {

			String fileName = sourceFormatterMessage.getFileName();

			messages.add(
				_getMessage(
					fileName.substring(rootDirName.length() + 1),
					sourceFormatterMessage.getLineNumber(),
					sourceFormatterMessage.getMessage()));
		}

		Assert.assertEquals(
			String.join("\n", new TreeSet<>(Arrays.asList(expectedMessages))),
			String.join("\n", messages));
	}

	private static final String _FIRST_WEB_DIR_NAME =
		"modules/apps/first/first-web/src/main";

	private Object _gitTopLevelFolder;
	private Field _gitTopLevelFolderField;
	private File _rootDir;

}