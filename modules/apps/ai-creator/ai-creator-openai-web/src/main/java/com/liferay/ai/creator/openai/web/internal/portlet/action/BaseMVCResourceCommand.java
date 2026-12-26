/**
 * SPDX-FileCopyrightText: (c) 2023 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.ai.creator.openai.web.internal.portlet.action;

import com.liferay.ai.creator.openai.configuration.manager.AICreatorOpenAIConfigurationManager;
import com.liferay.ai.creator.openai.web.internal.client.AICreatorOpenAIClient;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.portlet.JSONPortletResponseUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.WebKeys;

import jakarta.portlet.ResourceRequest;
import jakarta.portlet.ResourceResponse;

import java.util.Locale;
import java.util.function.Function;

import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferencePolicy;
import org.osgi.service.component.annotations.ReferencePolicyOption;

/**
 * @author Roberto Díaz
 * @author Lourdes Fernández Besada
 */
public abstract class BaseMVCResourceCommand
	extends com.liferay.portal.kernel.portlet.bridges.mvc.
				BaseMVCResourceCommand {

	protected void addDisabledConfigurationErrorMessage(
			ResourceRequest resourceRequest, ResourceResponse resourceResponse)
		throws Exception {

		_addErrorMessage(
			locale -> language.get(
				locale,
				"openai-is-disabled.-enable-openai-from-the-settings-page-or-" +
					"contact-your-administrator"),
			resourceRequest, resourceResponse);
	}

	protected void addInvalidAPIKeyErrorMessage(
			ResourceRequest resourceRequest, ResourceResponse resourceResponse)
		throws Exception {

		_addErrorMessage(
			locale -> language.get(
				locale,
				"authentication-is-needed-to-use-this-feature.-contact-your-" +
					"administrator-to-add-an-api-key-in-instance-or-site-" +
						"settings"),
			resourceRequest, resourceResponse);
	}

	protected void addRequiredFieldErrorMessage(
			ResourceRequest resourceRequest, ResourceResponse resourceResponse,
			String fieldName)
		throws Exception {

		_addErrorMessage(
			locale -> language.format(locale, "the-x-is-required", fieldName),
			resourceRequest, resourceResponse);
	}

	protected void handleAICreatorOpenAIClientExceptionMessages(
			ResourceRequest resourceRequest, ResourceResponse resourceResponse,
			String message)
		throws Exception {

		JSONPortletResponseUtil.writeJSON(
			resourceRequest, resourceResponse,
			JSONUtil.put("error", JSONUtil.put("message", message)));
	}

	@Reference(
		policy = ReferencePolicy.DYNAMIC,
		policyOption = ReferencePolicyOption.GREEDY
	)
	protected volatile AICreatorOpenAIClient aiCreatorOpenAIClient;

	@Reference
	protected AICreatorOpenAIConfigurationManager
		aiCreatorOpenAIConfigurationManager;

	@Reference
	protected Language language;

	private void _addErrorMessage(
			Function<Locale, String> messageFunction,
			ResourceRequest resourceRequest, ResourceResponse resourceResponse)
		throws Exception {

		ThemeDisplay themeDisplay = (ThemeDisplay)resourceRequest.getAttribute(
			WebKeys.THEME_DISPLAY);

		JSONPortletResponseUtil.writeJSON(
			resourceRequest, resourceResponse,
			JSONUtil.put(
				"error",
				JSONUtil.put(
					"message", messageFunction.apply(themeDisplay.getLocale())
				).put(
					"retry", false
				)));
	}

}