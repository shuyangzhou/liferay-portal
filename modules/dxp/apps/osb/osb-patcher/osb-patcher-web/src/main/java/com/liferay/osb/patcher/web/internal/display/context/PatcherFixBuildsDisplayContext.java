/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.osb.patcher.web.internal.display.context;

import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItem;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItemListBuilder;
import com.liferay.osb.patcher.configuration.PatcherConfiguration;
import com.liferay.osb.patcher.constants.WorkflowConstants;
import com.liferay.osb.patcher.model.PatcherBuild;
import com.liferay.osb.patcher.model.PatcherFix;
import com.liferay.osb.patcher.service.PatcherFixLocalServiceUtil;
import com.liferay.osb.patcher.util.JenkinsUtil;
import com.liferay.osb.patcher.util.PatcherBuildUtil;
import com.liferay.portal.kernel.language.LanguageUtil;
import com.liferay.portal.kernel.portlet.url.builder.PortletURLBuilder;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;

import jakarta.portlet.RenderResponse;

import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * @author Eudaldo Alonso
 */
public class PatcherFixBuildsDisplayContext {

	public PatcherFixBuildsDisplayContext(
		HttpServletRequest httpServletRequest,
		PatcherConfiguration patcherConfiguration,
		RenderResponse renderResponse) {

		_httpServletRequest = httpServletRequest;
		_patcherConfiguration = patcherConfiguration;
		_renderResponse = renderResponse;

		_themeDisplay = (ThemeDisplay)httpServletRequest.getAttribute(
			WebKeys.THEME_DISPLAY);
	}

	public List<DropdownItem> getDropdownItems(PatcherBuild patcherBuild) {
		PatcherFix patcherFix = PatcherFixLocalServiceUtil.fetchPatcherFix(
			getPatcherFixId());

		return DropdownItemListBuilder.add(
			() ->
				Validator.isNotNull(patcherFix.getGitHash()) &&
				JenkinsUtil.isValidJenkinsSetup(_themeDisplay.getCompanyId()) &&
				JenkinsUtil.isValidSendDistJenkinsRequest(patcherBuild),
			dropdownItem -> {
				dropdownItem.putData("action", "submitForm");
				dropdownItem.putData(
					"url",
					PortletURLBuilder.createActionURL(
						_renderResponse
					).setActionName(
						"/patcher/build_builds"
					).setRedirect(
						_themeDisplay.getURLCurrent()
					).setParameter(
						"patcherBuildId", patcherBuild.getPatcherBuildId()
					).buildString());
				dropdownItem.setLabel(
					LanguageUtil.get(_httpServletRequest, "build"));
			}
		).add(
			() ->
				patcherBuild.getStatus() ==
					WorkflowConstants.STATUS_BUILD_COMPLETE,
			dropdownItem -> {
				dropdownItem.putData("action", "submitForm");
				dropdownItem.putData(
					"url",
					PortletURLBuilder.createActionURL(
						_renderResponse
					).setActionName(
						"/patcher/test_builds"
					).setRedirect(
						_themeDisplay.getURLCurrent()
					).setParameter(
						"patcherBuildId", patcherBuild.getPatcherBuildId()
					).setParameter(
						"status",
						WorkflowConstants.STATUS_BUILD_QA_AUTOMATION_STARTED
					).buildString());
				dropdownItem.setLabel(
					LanguageUtil.get(_httpServletRequest, "test"));
			}
		).add(
			() ->
				patcherBuild.getStatus() ==
					WorkflowConstants.STATUS_BUILD_COMPLETE,
			dropdownItem -> {
				dropdownItem.putData("action", "submitForm");
				dropdownItem.putData(
					"url",
					PortletURLBuilder.createActionURL(
						_renderResponse
					).setActionName(
						"/patcher/test_builds"
					).setRedirect(
						_themeDisplay.getURLCurrent()
					).setParameter(
						"patcherBuildId", patcherBuild.getPatcherBuildId()
					).setParameter(
						"status",
						WorkflowConstants.
							STATUS_BUILD_QA_AUTOMATION_STARTED_SMOKE_ONLY
					).buildString());
				dropdownItem.setLabel(
					LanguageUtil.get(_httpServletRequest, "smoke-test"));
			}
		).add(
			() ->
				patcherBuild.getStatus() ==
					WorkflowConstants.STATUS_BUILD_COMPLETE,
			dropdownItem -> {
				String downloadPath = PatcherBuildUtil.getDownloadPath(
					patcherBuild.getFileName());

				String hotfixURL =
					_patcherConfiguration.patcherBuildDownloadURL() + "/" +
						downloadPath;

				dropdownItem.setHref(hotfixURL);

				dropdownItem.setIcon("download");
				dropdownItem.setLabel(
					LanguageUtil.get(_httpServletRequest, "download"));
			}
		).build();
	}

	public long getPatcherFixId() {
		if (_patcherFixId != null) {
			return _patcherFixId;
		}

		_patcherFixId = ParamUtil.getLong(_httpServletRequest, "patcherFixId");

		return _patcherFixId;
	}

	private final HttpServletRequest _httpServletRequest;
	private final PatcherConfiguration _patcherConfiguration;
	private Long _patcherFixId;
	private final RenderResponse _renderResponse;
	private final ThemeDisplay _themeDisplay;

}