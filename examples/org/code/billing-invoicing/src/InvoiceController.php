<?php

namespace Billing;

class InvoiceController
{
    public function issue(string $order): Invoice
    {
        return new Invoice($order, 0);
    }
}
