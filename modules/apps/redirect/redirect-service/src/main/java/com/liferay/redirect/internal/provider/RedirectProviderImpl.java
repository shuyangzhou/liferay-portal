/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.redirect.internal.provider;

import com.google.re2j.Matcher;
import com.google.re2j.Pattern;

import com.liferay.osgi.util.configuration.ConfigurationTrackerMap;
import com.liferay.portal.configuration.metatype.bnd.util.ConfigurableUtil;
import com.liferay.portal.configuration.module.configuration.ScopedConfigurationTrackerMapFactory;
import com.liferay.portal.kernel.model.GroupConstants;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.redirect.constants.RedirectConstants;
import com.liferay.redirect.internal.configuration.RedirectPatternConfiguration;
import com.liferay.redirect.internal.util.PatternUtil;
import com.liferay.redirect.matcher.UserAgentMatcher;
import com.liferay.redirect.model.RedirectEntry;
import com.liferay.redirect.model.RedirectPatternEntry;
import com.liferay.redirect.provider.RedirectProvider;
import com.liferay.redirect.service.RedirectEntryLocalService;

import java.util.Dictionary;
import java.util.List;
import java.util.Objects;

import org.osgi.framework.BundleContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Adolfo Pérez
 */
@Component(service = RedirectProvider.class)
public class RedirectProviderImpl implements RedirectProvider {

	@Override
	public Redirect getRedirect(
		long groupId, String friendlyURL, String fullURL, String userAgent) {

		if (friendlyURL.contains("/control_panel/manage")) {
			return null;
		}

		RedirectEntry redirectEntry =
			_redirectEntryLocalService.fetchRedirectEntry(
				groupId, fullURL, false);

		if (redirectEntry == null) {
			redirectEntry = _redirectEntryLocalService.fetchRedirectEntry(
				groupId, friendlyURL, true);
		}

		if (redirectEntry != null) {
			return new RedirectImpl(
				redirectEntry.getDestinationURL(), redirectEntry.isPermanent());
		}

		List<RedirectPatternEntry> redirectPatternEntries =
			_configurationTrackerMap.getService(groupId);

		if (redirectPatternEntries == null) {
			return null;
		}

		Boolean crawlerUserAgent = null;

		for (RedirectPatternEntry redirectPatternEntry :
				redirectPatternEntries) {

			String patternUserAgent = redirectPatternEntry.getUserAgent();

			if (Validator.isNotNull(patternUserAgent) &&
				Validator.isNotNull(userAgent) &&
				!Objects.equals(
					RedirectConstants.USER_AGENT_ALL, patternUserAgent)) {

				if (crawlerUserAgent == null) {
					crawlerUserAgent = _userAgentMatcher.isCrawlerUserAgent(
						userAgent);
				}

				if (!_isUserAgentMatch(crawlerUserAgent, patternUserAgent)) {
					continue;
				}
			}

			Pattern pattern = redirectPatternEntry.getPattern();

			Matcher matcher = pattern.matcher(friendlyURL);

			if (matcher.matches()) {
				return new RedirectImpl(
					matcher.replaceFirst(
						redirectPatternEntry.getDestinationURL()),
					false);
			}
		}

		return null;
	}

	@Override
	public List<RedirectPatternEntry> getRedirectPatternEntries(long groupId) {
		return _configurationTrackerMap.getService(groupId);
	}

	@Activate
	protected void activate(BundleContext bundleContext) {
		_configurationTrackerMap =
			ScopedConfigurationTrackerMapFactory.openScopedSingleValueMap(
				bundleContext, RedirectPatternConfiguration.class,
				(dictionary, emitter) -> {
					long groupId = GetterUtil.getLong(
						dictionary.get("groupId"),
						GroupConstants.DEFAULT_PARENT_GROUP_ID);

					if (groupId != GroupConstants.DEFAULT_PARENT_GROUP_ID) {
						emitter.emit(groupId);
					}
				},
				this::_getRedirectPatternEntries);
	}

	@Deactivate
	protected void deactivate() {
		_configurationTrackerMap.close();
	}

	private List<RedirectPatternEntry> _getRedirectPatternEntries(
		Dictionary<String, ?> dictionary) {

		RedirectPatternConfiguration redirectPatternConfiguration =
			ConfigurableUtil.createConfigurable(
				RedirectPatternConfiguration.class, dictionary);

		return PatternUtil.parse(redirectPatternConfiguration.patternStrings());
	}

	private boolean _isUserAgentMatch(
		boolean crawlerUserAgent, String patternUserAgent) {

		if (crawlerUserAgent) {
			return Objects.equals(
				RedirectConstants.USER_AGENT_BOT, patternUserAgent);
		}

		return Objects.equals(
			RedirectConstants.USER_AGENT_HUMAN, patternUserAgent);
	}

	private ConfigurationTrackerMap<Long, List<RedirectPatternEntry>>
		_configurationTrackerMap;

	@Reference
	private RedirectEntryLocalService _redirectEntryLocalService;

	@Reference
	private UserAgentMatcher _userAgentMatcher;

	private static class RedirectImpl implements Redirect {

		public RedirectImpl(String destinationURL, boolean permanent) {
			_destinationURL = destinationURL;
			_permanent = permanent;
		}

		@Override
		public String getDestinationURL() {
			return _destinationURL;
		}

		@Override
		public boolean isPermanent() {
			return _permanent;
		}

		private final String _destinationURL;
		private final boolean _permanent;

	}

}