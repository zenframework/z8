Z8.define('Z8.application.sidebar.Sidebar', {
	extend: 'Z8.application.sidebar.Menu',

	cls: 'menu',
	tabIndex: 0,

	isOpen: false,

	htmlMarkup: function() {
		this.itemIndex = {};

		this.data = JSON.decode(JSON.encode(User.data));

		var handle = { tag: 'i', cls: 'handle fa fa-angle-right' };
		var logo = { cls: 'logo' };

		this.items = [handle, logo];
		return this.callParent();
	},

	completeRender: function() {
		this.callParent();

		this.handle = DOM.selectNode('.handle');

		DOM.on(this, 'focus', this.onFocus, this, true);
		DOM.on(this, 'blur', this.onBlur, this, true);
		DOM.on(this, 'mouseOver', this.onMouseOver, this);
		DOM.on(this, 'mouseOut', this.onMouseOut, this);
	},

	onDestroy: function() {
		DOM.un(this, 'focus', this.onFocus, this, true);
		DOM.un(this, 'blur', this.onBlur, this, true);
		DOM.un(this, 'mouseOver', this.onMouseOver, this);
		DOM.un(this, 'mouseOut', this.onMouseOut, this);
		DOM.un(document.body, 'mouseDown', this.monitorOuterClick, this);
		this.callParent();
	},

	setEnabled: function(enabled) {
		DOM.swapCls(this, !enabled, 'disabled');
		this.callParent(enabled);
	},

	open: function() {
		if(this.isOpen)
			return;

		DOM.addCls(this, 'open', 10);
		this.isOpen = true;

		this.focus();

		DOM.on(document.body, 'mouseDown', this.monitorOuterClick, this);

		this.fireEvent('open', this);
	},

	close: function() {
		if(!this.isOpen)
			return;

		this.deactivate();

		DOM.un(document.body, 'mouseDown', this.monitorOuterClick, this);

		DOM.removeCls(this, 'open');
		DOM.setCssText(this, '', 100);

		this.isOpen = false;

		this.fireEvent('close', this);
	},

	toggle: function() {
		this.isOpen ? this.close() : this.open();
	},

	monitorOuterClick: function(event) {
		var target = event.target;

		if(!this.isInnerElement(target))
			this.close();
	},

	onSelectItem: function(item) {
		this.close();
		Z8.callback(this.handler, this.scope, item.data);
	},

	onFocus: function(event, target) {
		this.open();
	},

	isInnerElement: function(element) {
		return DOM.isParentOf(this, element) || DOM.isParentOf(this.owner, element);
	},

	onBlur: function(event, target) {
		if(this.closeOnBlur && !DOM.isParentOf(this, event.relatedTarget))
			this.close();
	},

	onMouseOver: function(event, target) {
		if(!this.isOpen && target == this.handle)
			this.open();
	},

	onMouseOut: function(event, target) {
		var target = event.relatedTarget;
		if(this.closeOnMouseOut && target != null && !this.isInnerElement(target))
			this.close();
//		this.closeOnMouseOut = true;
	},

	onKeyDown: function(event, target) {
		var key = event.getKey();

		if(key == Event.ESC) {
			this.close();
			event.stopEvent();
		} else
			this.callParent(event, target);
	}
});

(function () {
	'use strict';

	function init() {
		var root = document.documentElement;
		if (getComputedStyle(root).getPropertyValue('--sidebar-native').trim() === '1') return;

		var selector = '.viewport > .menu';
		var pending = false;
		var moving = new Set();

		function update() {
			pending = false;
			document.querySelectorAll(selector + '.open:not(.disabled) > .item.active > .submenu')
				.forEach(function (submenu) {
					var item = submenu.parentElement;
					var row = item.getBoundingClientRect();
					var panel = item.parentElement.getBoundingClientRect();
					var start = Math.max(0, panel.top);
					var end = Math.min(root.clientHeight, panel.bottom);
					var style = submenu.style;

					if (row.bottom <= start || row.top >= end || end <= start) {
						style.visibility = 'hidden';
						return;
					}

					style.removeProperty('visibility');
					style.setProperty('--sidebar-limit', (end - start) + 'px');
					style.setProperty('--sidebar-x', (panel.right - 2) + 'px');
					var height = submenu.getBoundingClientRect().height;
					var top = Math.max(start, Math.min(row.top, end - height));
					style.setProperty('--sidebar-y', top + 'px');
				});

			moving.forEach(function (menu) {
				if (!menu.isConnected) moving.delete(menu);
			});
			if (moving.size) schedule();
		}

		function schedule() {
			if (pending) return;
			pending = true;
			window.requestAnimationFrame(update);
		}

		function transition(event) {
			if (event.propertyName !== 'left') return;
			if (event.type === 'transitionstart' && event.target.matches(selector)) {
				moving.add(event.target);
			} else {
				moving.delete(event.target);
			}
			schedule();
		}

		document.addEventListener('transitionstart', transition);
		document.addEventListener('transitionend', transition);
		document.addEventListener('transitioncancel', transition);
		window.addEventListener('resize', schedule);
		document.addEventListener('scroll', function (event) {
			if (event.target === document || event.target.matches(selector)) schedule();
		}, true);

		// Меню может появиться после авторизации или обновиться частично.
		var observer = new MutationObserver(function (records) {
			if (records.some(function (record) {
				return record.target.closest(selector) ||
					Array.prototype.some.call(record.addedNodes, function (node) {
						return node.nodeType === 1 &&
							(node.matches(selector) || node.querySelector(selector));
					});
			})) schedule();
		});
		observer.observe(document.body, {
			subtree: true,
			childList: true,
			attributes: true,
			attributeFilter: ['class']
		});
		update();
	}

	if (document.readyState === 'loading') {
		document.addEventListener('DOMContentLoaded', init, { once: true });
	} else {
		init();
	}
})();
